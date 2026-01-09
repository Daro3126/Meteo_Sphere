package postgres

import (
	"context"
	"database/sql"
	"errors"
	"fmt"
	"time"

	"github.com/jackc/pgx/v5/pgxpool"
)

// ActiveConnection represents an active PostgreSQL session extracted
// from pg_stat_activity. It contains details about the backend process.
type ActiveConnection struct {
	PID          int       `json:"pid"`
	Utilisateur  string    `json:"utilisateur"`
	Application  string    `json:"application"`
	Etat         string    `json:"etat"`
	Requete      string    `json:"requete"`
	DebutRequete time.Time `json:"debut_requete"`
}

// BlockingLock represents an ungranted lock within the PostgreSQL system.
// It provides visibility into potential blocking relationships.
type BlockingLock struct {
	TypeVerrou    string `json:"type_verrou"`
	BaseDeDonnees string `json:"base_de_donnees"`
	TableVerrou   string `json:"table_verrou"`
}

// DatabaseTransaction provides statistics regarding committed and rolled-back
// transactions per database.
type DatabaseTransaction struct {
	BaseDeDonnees        string `json:"base_de_donnees"`
	TransactionsValide   int64  `json:"transactions_valide"`
	TransactionsInvalide int64  `json:"transactions_invalide"`
}

// TableActivity contains metrics related to sequential and index scans
// for user-defined tables in PostgreSQL.
type TableActivity struct {
	Table        string `json:"table"`
	LectureSeq   int64  `json:"lecture_seq"`
	LectureIndex int64  `json:"lecture_index"`
}

// IndexActivity holds scan-related metrics for user-defined indexes.
type IndexActivity struct {
	Index        string `json:"index"`
	LectureIndex int64  `json:"lecture_index"`
	TuplesLus    int64  `json:"tuples_lus"`
}

var pool *pgxpool.Pool

// ErrNoDatabaseInit is returned when any database operation is attempted
// before the connection pool has been properly initialized.
var ErrNoDatabaseInit = errors.New("Database has not been initialized")

// InitDB initializes the global PostgreSQL connection pool and verifies
// connectivity using a Ping operation.
//
// It must be called before any query-related function.
// Returns an error if initialization fails.

func InitDB(connection string) error {
	ctx := context.Background()

	var err error
	pool, err = pgxpool.New(ctx, connection)
	if err != nil {
		return fmt.Errorf("pgxpool.New: %w", err)
	}

	if err := pool.Ping(ctx); err != nil {
		pool.Close()
		pool = nil
		return fmt.Errorf("ping database: %w", err)
	}

	return nil
}

// IsConnected returns true if the database connection pool is initialized.
func IsConnected() bool {
	return pool != nil
}

// Close closes the database connection pool.
func Close() {
	if pool != nil {
		pool.Close()
		pool = nil
	}
}

// GetActiveConnections returns a list of currently active PostgreSQL backend
// sessions (excluding the current process). The data is retrieved from
// pg_stat_activity.
func GetActiveConnections() ([]ActiveConnection, error) {
	if pool == nil {
		return nil, ErrNoDatabaseInit
	}

	ctx := context.Background()
	query := `
		SELECT pid, usename, application_name, state, query, query_start 
		FROM pg_stat_activity
		WHERE pid <> pg_backend_pid()
		  AND datname IS NOT NULL
		  AND state IS NOT NULL
		ORDER BY query_start DESC
	`

	rows, err := pool.Query(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var connections []ActiveConnection

	for rows.Next() {
		var pid int
		var userName, appName, state, queryText sql.NullString
		var queryStart sql.NullTime

		if err := rows.Scan(&pid, &userName, &appName, &state, &queryText, &queryStart); err != nil {
			return nil, err
		}

		conn := ActiveConnection{
			PID:         pid,
			Utilisateur: userName.String,
			Application: appName.String,
			Etat:        state.String,
			Requete:     queryText.String,
		}

		if queryStart.Valid {
			conn.DebutRequete = queryStart.Time
		}

		connections = append(connections, conn)
	}

	return connections, nil
}

// GetBlockingLocks retrieves all ungranted locks from pg_locks,
// showing potential blocking situations across databases and relations.
func GetBlockingLocks() ([]BlockingLock, error) {
	if pool == nil {
		return nil, ErrNoDatabaseInit
	}

	ctx := context.Background()
	query := `
		SELECT l.locktype,
			   COALESCE(d.datname, 'unknown') as database,
			   CASE 
					WHEN l.relation IS NOT NULL THEN l.relation::regclass::text 
					ELSE 'unknown' 
			   END as relation
		FROM pg_locks l
		LEFT JOIN pg_database d ON d.oid = l.database
		WHERE NOT l.granted
		ORDER BY l.locktype
	`

	rows, err := pool.Query(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var locks []BlockingLock

	for rows.Next() {
		var lockType, database, relation sql.NullString

		if err := rows.Scan(&lockType, &database, &relation); err != nil {
			return nil, err
		}

		locks = append(locks, BlockingLock{
			TypeVerrou:    lockType.String,
			BaseDeDonnees: database.String,
			TableVerrou:   relation.String,
		})
	}

	return locks, nil
}

// GetDatabaseTransactions returns transaction statistics for each
// non-template database, including committed and rolled-back counts.
func GetDatabaseTransactions() ([]DatabaseTransaction, error) {
	if pool == nil {
		return nil, ErrNoDatabaseInit
	}

	ctx := context.Background()
	query := `
		SELECT datname, xact_commit, xact_rollback
		FROM pg_stat_database
		WHERE datname IS NOT NULL
		  AND datname NOT IN ('template0', 'template1')
		ORDER BY datname
	`

	rows, err := pool.Query(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var transactions []DatabaseTransaction

	for rows.Next() {
		var dbName sql.NullString
		var valid, invalid sql.NullInt64

		if err := rows.Scan(&dbName, &valid, &invalid); err != nil {
			return nil, err
		}

		transactions = append(transactions, DatabaseTransaction{
			BaseDeDonnees:        dbName.String,
			TransactionsValide:   valid.Int64,
			TransactionsInvalide: invalid.Int64,
		})
	}

	return transactions, nil
}

// GetTableActivities returns statistics about sequential and index scans
// for user-defined tables in the public schema only, sorted by total scan count.
func GetTableActivities() ([]TableActivity, error) {
	if pool == nil {
		return nil, ErrNoDatabaseInit
	}

	ctx := context.Background()
	query := `
		SELECT relname, seq_scan, idx_scan 
		FROM pg_stat_user_tables
		WHERE schemaname = 'public'
		ORDER BY (seq_scan + idx_scan) DESC
		LIMIT 100
	`

	rows, err := pool.Query(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var tables []TableActivity

	for rows.Next() {
		var table sql.NullString
		var seqScan, idxScan sql.NullInt64

		if err := rows.Scan(&table, &seqScan, &idxScan); err != nil {
			return nil, err
		}

		tables = append(tables, TableActivity{
			Table:        table.String,
			LectureSeq:   seqScan.Int64,
			LectureIndex: idxScan.Int64,
		})
	}

	return tables, nil
}

// GetIndexActivities returns scan statistics for user-defined indexes
// in the public schema only, ordered by scan frequency.
func GetIndexActivities() ([]IndexActivity, error) {
	if pool == nil {
		return nil, ErrNoDatabaseInit
	}

	ctx := context.Background()
	query := `
		SELECT indexrelname, idx_scan, idx_tup_read 
		FROM pg_stat_user_indexes
		WHERE schemaname = 'public'
		ORDER BY idx_scan DESC
		LIMIT 100
	`

	rows, err := pool.Query(ctx, query)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var indexes []IndexActivity

	for rows.Next() {
		var indexName sql.NullString
		var idxScan, idxTupRead sql.NullInt64

		if err := rows.Scan(&indexName, &idxScan, &idxTupRead); err != nil {
			return nil, err
		}

		indexes = append(indexes, IndexActivity{
			Index:        indexName.String,
			LectureIndex: idxScan.Int64,
			TuplesLus:    idxTupRead.Int64,
		})
	}

	return indexes, nil
}
