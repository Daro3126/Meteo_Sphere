// Package docker provides a abstraction layer
// for interacting with the Docker API, including container inspection,
// start, stop, restart operations and system-wide container status.
package docker

import (
	"context"
	"fmt"
	"strings"
	"time"

	"github.com/docker/docker/api/types/container"
	"github.com/docker/docker/client"
)

// ErrClientNil is returned when the provided Docker client is nil.
// This prevents panics caused by calling methods on an uninitialized client.
var ErrClientNil = fmt.Errorf("Docker client cannot be nil")

// ErrContainerIDVide is returned when a container ID is empty.
// This usually indicates missing or invalid input.
var ErrContainerIDVide = fmt.Errorf("container ID cannot be empty")

// ContainerStatus represents a simplified and serializable view
// of a Docker container state, suitable for API responses or UI consumption.
type ContainerStatus struct {
	ID      string `json:"id"`
	Name    string `json:"name"`
	Status  string `json:"status"`
	State   string `json:"state"`
	Image   string `json:"image"`
	Created int64  `json:"created"`
}

// Client defines the abstraction interface for interacting with Docker.
// This makes the module testable by allowing mocked clients.
type Client interface {
	ContainerList(ctx context.Context, options container.ListOptions) ([]container.Summary, error)
	ContainerStart(ctx context.Context, containerID string, options container.StartOptions) error
	ContainerStop(ctx context.Context, containerID string, options container.StopOptions) error
	ContainerRestart(ctx context.Context, containerID string, options container.StopOptions) error
	Close() error
}

// ClientAPI is the concrete implementation wrapping the official Docker API client.
type ClientAPI struct {
	client *client.Client
}

// NewClientAPI initializes a Docker client using environment variables.
// The API version negotiation is performed automatically.
// Returns a ready-to-use client or an error if creation fails.
func NewClientAPI() (Client, error) {
	c, err := client.NewClientWithOpts(client.FromEnv, client.WithAPIVersionNegotiation())
	if err != nil {
		return nil, fmt.Errorf("failed to create Docker client: %w", err)
	}
	return &ClientAPI{client: c}, nil
}

// ContainerList returns a list of Docker containers visible to the client.
func (api *ClientAPI) ContainerList(ctx context.Context, options container.ListOptions) ([]container.Summary, error) {
	return api.client.ContainerList(ctx, options)
}

// ContainerStart starts a container identified by its ID.
func (api *ClientAPI) ContainerStart(ctx context.Context, id string, options container.StartOptions) error {
	return api.client.ContainerStart(ctx, id, options)
}

// ContainerStop stops a container identified by its ID.
func (api *ClientAPI) ContainerStop(ctx context.Context, id string, options container.StopOptions) error {
	return api.client.ContainerStop(ctx, id, options)
}

// ContainerRestart restarts a container identified by its ID.
func (api *ClientAPI) ContainerRestart(ctx context.Context, id string, options container.StopOptions) error {
	return api.client.ContainerRestart(ctx, id, options)
}

// Close releases all underlying resources used by the Docker client.
func (api *ClientAPI) Close() error {
	return api.client.Close()
}

// GetContainersStatus retrieves status information for all Docker containers.
// Returned data includes ID, name, status, state, image, and creation timestamp.
// Returns an error if the Docker client is nil or the query fails.
func GetContainersStatus(ctx context.Context, cli Client) ([]ContainerStatus, error) {
	if cli == nil {
		return nil, ErrClientNil
	}

	ctx, cancel := context.WithTimeout(ctx, 30*time.Second)
	defer cancel()

	containers, err := cli.ContainerList(ctx, container.ListOptions{All: true})
	if err != nil {
		return nil, fmt.Errorf("failed to retrieve container list: %w", err)
	}

	result := make([]ContainerStatus, 0, len(containers))
	for _, c := range containers {
		name := ""
		if len(c.Names) > 0 {
			name = strings.TrimPrefix(c.Names[0], "/")
		}

		result = append(result, ContainerStatus{
			ID:      c.ID[:12],
			Name:    name,
			Status:  c.Status,
			State:   c.State,
			Image:   c.Image,
			Created: c.Created,
		})
	}
	return result, nil
}

// StartContainer starts a container given its ID.
// Returns an error if the Docker client is nil, if the ID is empty,
// or if the Docker operation fails.
func StartContainer(ctx context.Context, client Client, containerID string) error {
	if client == nil {
		return ErrClientNil
	}
	if containerID == "" {
		return ErrContainerIDVide
	}

	ctx, cancel := context.WithTimeout(ctx, 30*time.Second)
	defer cancel()

	if err := client.ContainerStart(ctx, containerID, container.StartOptions{}); err != nil {
		return fmt.Errorf("failed to start container %s: %w", containerID, err)
	}
	return nil
}

// StopContainer stops a running container given its ID.
// A 10-second timeout is used to allow proper shutdown.
func StopContainer(ctx context.Context, client Client, containerID string) error {
	if client == nil {
		return ErrClientNil
	}
	if containerID == "" {
		return ErrContainerIDVide
	}

	ctx, cancel := context.WithTimeout(ctx, 30*time.Second)
	defer cancel()

	timeout := 10
	if err := client.ContainerStop(ctx, containerID, container.StopOptions{Timeout: &timeout}); err != nil {
		return fmt.Errorf("failed to stop container %s: %w", containerID, err)
	}
	return nil
}

// RestartContainer restarts a container given its ID.
// Uses a 10-second timeout to properly stop the container before restart.
func RestartContainer(ctx context.Context, client Client, containerID string) error {
	if client == nil {
		return ErrClientNil
	}
	if containerID == "" {
		return ErrContainerIDVide
	}

	ctx, cancel := context.WithTimeout(ctx, 60*time.Second)
	defer cancel()

	timeout := 10
	if err := client.ContainerRestart(ctx, containerID, container.StopOptions{Timeout: &timeout}); err != nil {
		return fmt.Errorf("failed to restart container %s: %w", containerID, err)
	}
	return nil
}
