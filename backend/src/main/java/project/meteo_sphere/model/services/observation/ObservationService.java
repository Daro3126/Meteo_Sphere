package project.meteo_sphere.model.services.observation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import project.meteo_sphere.model.entities.Observation;
import project.meteo_sphere.repositories.ObservationRepository;
import project.meteo_sphere.model.entities.Departement;
import project.meteo_sphere.model.entities.Region;
import project.meteo_sphere.dto.StatResult;

import java.util.List;
import java.util.Optional;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.averagingDouble;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.summingDouble;

/**
 * Service layer for Observation entity.
 */
@Service
public class ObservationService implements IObservationService {

    @Autowired
    private ObservationRepository observationRepository;

    public Optional<Observation> getObservationById(Integer id) {
        return observationRepository.findById(id);
    }

    public List<Observation> getByStation(Integer idStation) {
        return observationRepository.findByStation_IdStation(idStation);
    }

    public List<Observation> getByPeriode(Integer idPeriode) {
        return observationRepository.findByPeriode_IdPeriode(idPeriode);
    }

    public Optional<Observation> getByStationAndPeriode(Integer idStation, Integer idPeriode){
        return observationRepository.findByPeriode_IdPeriodeAndStation_IdStation(idPeriode, idStation);
    } 

    public List<Observation> getByDepartement(Integer idDepartement) {
        return observationRepository.findByDepartement_IdDepartement(idDepartement);
    }

    public Double getAverageTemperatureByStation(Integer idStation){
        return observationRepository.findAverageTemperatureByStation(idStation);
    }
    
    public Double getMaxTemperatureByStation(Integer idStation){
        return observationRepository.findMaxTemperatureByStation(idStation);
    } 

    public Double getMinTemperatureByStation(Integer idStation){
        return observationRepository.findMinTemperatureByStation(idStation);
    }
    
    public Optional<Observation> getLatestByStation(Integer idStation){
        return observationRepository.findLatestByStation(idStation);
    }


    public Optional<StatResult> findColdestDepartement(Integer idPeriode) {
        List<Observation> obs = observationRepository.findAllByPeriode_IdPeriode(idPeriode);
        if (obs.isEmpty()) return Optional.empty();

        Map<Departement, Double> moyenneTm = obs.stream()
            .map(o -> new AbstractMap.SimpleEntry<>(o.getStation().getDepartement(), tm(o)))
            .filter(e -> e.getValue() != null)
            .collect(groupingBy(Map.Entry::getKey, averagingDouble(Map.Entry::getValue)));

        return moyenneTm.entrySet().stream()
            .min(Map.Entry.comparingByValue())
            .map(e -> new StatResult(
                e.getKey().getIdDepartement(),
                e.getKey().getNom(),
                round2(e.getValue())
            ));
    }

    public Optional<StatResult> findHottestDepartement(Integer idPeriode) {
        List<Observation> obs = observationRepository.findAllByPeriode_IdPeriode(idPeriode);
        if (obs.isEmpty()) return Optional.empty();

        Map<Departement, Double> moyenneTm = obs.stream()
            .map(o -> new AbstractMap.SimpleEntry<>(o.getStation().getDepartement(), tm(o)))
            .filter(e -> e.getValue() != null)
            .collect(groupingBy(Map.Entry::getKey, averagingDouble(Map.Entry::getValue)));

        return moyenneTm.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(e -> new StatResult(
                e.getKey().getIdDepartement(),
                e.getKey().getNom(),
                round2(e.getValue())
            ));
    }

    
    public Optional<StatResult> findColdestRegion(Integer idPeriode) {
        List<Observation> obs = observationRepository.findAllByPeriode_IdPeriode(idPeriode);
        if (obs.isEmpty()) return Optional.empty();

        Map<Region, Double> moyenneTm = obs.stream()
            .map(o -> new AbstractMap.SimpleEntry<>(o.getStation().getDepartement().getRegion(), tm(o)))
            .filter(e -> e.getValue() != null)
            .collect(groupingBy(Map.Entry::getKey, averagingDouble(Map.Entry::getValue)));

        return moyenneTm.entrySet().stream()
            .min(Map.Entry.comparingByValue())
            .map(e -> new StatResult(
                e.getKey().getIdRegion(),
                e.getKey().getNom(),
                round2(e.getValue())
            ));
    }

    public Optional<StatResult> findHottestRegion(Integer idPeriode) {
        List<Observation> obs = observationRepository.findAllByPeriode_IdPeriode(idPeriode);
        if (obs.isEmpty()) return Optional.empty();

        Map<Region, Double> moyenneTm = obs.stream()
            .map(o -> new AbstractMap.SimpleEntry<>(o.getStation().getDepartement().getRegion(), tm(o)))
            .filter(e -> e.getValue() != null)
            .collect(groupingBy(Map.Entry::getKey, averagingDouble(Map.Entry::getValue)));

        return moyenneTm.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(e -> new StatResult(
                e.getKey().getIdRegion(),
                e.getKey().getNom(),
                round2(e.getValue())
            ));
    }

    
    public Optional<Double> moyenneTmStationSurPeriode(Integer idStation, Integer idPeriode) {
        return observationRepository
            .findAllByStation_IdStationAndPeriode_IdPeriode(idStation, idPeriode).stream()
            .map(this::tm)
            .filter(Objects::nonNull)
            .mapToDouble(Double::doubleValue)
            .average()
            .stream().boxed()
            .map(this::round2)
            .findFirst();
    }

    public Optional<Double> maxTxStationSurPeriode(Integer idStation, Integer idPeriode) {
        return observationRepository
            .findAllByStation_IdStationAndPeriode_IdPeriode(idStation, idPeriode).stream()
            .map(this::tx)
            .filter(Objects::nonNull)
            .mapToDouble(Double::doubleValue)
            .max()
            .stream().boxed()
            .map(this::round2)
            .findFirst();
    }

    public Optional<Double> minTnStationSurPeriode(Integer idStation, Integer idPeriode) {
        return observationRepository
            .findAllByStation_IdStationAndPeriode_IdPeriode(idStation, idPeriode).stream()
            .map(this::tn)
            .filter(Objects::nonNull)
            .mapToDouble(Double::doubleValue)
            .min()
            .stream().boxed()
            .map(this::round2)
            .findFirst();
    }

    public Optional<Double> totalPluieRrStationSurPeriode(Integer idStation, Integer idPeriode) {
        double sum = observationRepository
            .findAllByStation_IdStationAndPeriode_IdPeriode(idStation, idPeriode).stream()
            .map(this::rr)
            .filter(Objects::nonNull)
            .mapToDouble(Double::doubleValue)
            .sum();
        return Optional.of(round2(sum));
    }

    public List<StatResult> nbJoursCaniculeParRegion(Integer idPeriode) {
        List<Observation> obs = observationRepository.findAllByPeriode_IdPeriode(idPeriode);

        Map<Region, Double> total = obs.stream()
            .map(o -> new AbstractMap.SimpleEntry<>(o.getStation().getDepartement().getRegion(), nbCanicule(o)))
            .filter(e -> e.getValue() != null)
            .collect(groupingBy(Map.Entry::getKey, summingDouble(Map.Entry::getValue)));

        return total.entrySet().stream()
            .sorted(Map.Entry.<Region, Double>comparingByValue().reversed())
            .map(e -> new StatResult(
                e.getKey().getIdRegion(),
                e.getKey().getNom(),
                round2(e.getValue())
            ))
            .collect(Collectors.toList());
    }

    public List<StatResult> nbJoursCaniculeParDepartement(Integer idPeriode) {
        List<Observation> obs = observationRepository.findAllByPeriode_IdPeriode(idPeriode);

        Map<Departement, Double> total = obs.stream()
            .map(o -> new AbstractMap.SimpleEntry<>(o.getStation().getDepartement(), nbCanicule(o)))
            .filter(e -> e.getValue() != null)
            .collect(groupingBy(Map.Entry::getKey, summingDouble(Map.Entry::getValue)));

        return total.entrySet().stream()
            .sorted(Map.Entry.<Departement, Double>comparingByValue().reversed())
            .map(e -> new StatResult(
                e.getKey().getIdDepartement(),
                e.getKey().getNom(),
                round2(e.getValue())
            ))
            .collect(Collectors.toList());
    }

    public List<StatResult> nbJoursGelParRegion(Integer idPeriode) {
        List<Observation> obs = observationRepository.findAllByPeriode_IdPeriode(idPeriode);

        Map<Region, Double> total = obs.stream()
            .map(o -> new AbstractMap.SimpleEntry<>(o.getStation().getDepartement().getRegion(), nbGel(o)))
            .filter(e -> e.getValue() != null)
            .collect(groupingBy(Map.Entry::getKey, summingDouble(Map.Entry::getValue)));

        return total.entrySet().stream()
            .sorted(Map.Entry.<Region, Double>comparingByValue().reversed())
            .map(e -> new StatResult(
                e.getKey().getIdRegion(),
                e.getKey().getNom(),
                round2(e.getValue())
            ))
            .collect(Collectors.toList());
    }

    public List<StatResult> nbJoursGelParDepartement(Integer idPeriode) {
        List<Observation> obs = observationRepository.findAllByPeriode_IdPeriode(idPeriode);

        Map<Departement, Double> total = obs.stream()
            .map(o -> new AbstractMap.SimpleEntry<>(o.getStation().getDepartement(), nbGel(o)))
            .filter(e -> e.getValue() != null)
            .collect(groupingBy(Map.Entry::getKey, summingDouble(Map.Entry::getValue)));

        return total.entrySet().stream()
            .sorted(Map.Entry.<Departement, Double>comparingByValue().reversed())
            .map(e -> new StatResult(
                e.getKey().getIdDepartement(),
                e.getKey().getNom(),
                round2(e.getValue())
            ))
            .collect(Collectors.toList());
    }

    
    private Double round2(Double v) {
        if (v == null) return null;
        return Math.round(v * 100.0) / 100.0;
    }

    
    private Double numberSmart(Object bean, String... exactCandidateGetters) {
        for (String g : exactCandidateGetters) {
            try {
                Method m = bean.getClass().getMethod(g);
                Object v = m.invoke(bean);
                if (v instanceof Number) return ((Number) v).doubleValue();
            } catch (ReflectiveOperationException ignored) {}
        }
        return null;
    }

    
    private Double numberByKeywords(Object bean, String... keywords) {
        Method[] methods = bean.getClass().getMethods();
        for (Method m : methods) {
            if (m.getParameterCount() != 0) continue;

            Class<?> rt = m.getReturnType();
            boolean numeric = Number.class.isAssignableFrom(rt)
                    || rt.equals(double.class) || rt.equals(float.class)
                    || rt.equals(int.class) || rt.equals(long.class);
            if (!numeric) continue;

            String name = m.getName().toLowerCase(Locale.ROOT);
            if (!(name.startsWith("get") || name.startsWith("is"))) continue;

            String base = name.replaceFirst("^(get|is)", "")
                              .replace("_","")
                              .replace("-","");

            for (String kw : keywords) {
                String nkw = kw.toLowerCase(Locale.ROOT).replace("_","").replace("-","");
                if (base.contains(nkw)) {
                    try {
                        Object v = m.invoke(bean);
                        if (v instanceof Number) return ((Number) v).doubleValue();
                    } catch (ReflectiveOperationException ignored) {}
                }
            }
        }
        return null;
    }

    
    private Double tm(Observation o) {
        Double v = numberSmart(o, "getTm", "getTemperatureMoyenne", "getTempMoyenne", "getTmoy");
        return (v != null) ? v : numberByKeywords(o, "tm", "tempmoy", "temperaturemoyenne", "moyenne", "avg");
    }

    private Double tx(Observation o) {
        Double v = numberSmart(o, "getTx", "getTemperatureMax", "getTempMax", "getTmax");
        return (v != null) ? v : numberByKeywords(o, "tx", "tmax", "temperaturemax", "max");
    }

    private Double tn(Observation o) {
        Double v = numberSmart(o, "getTn", "getTemperatureMin", "getTempMin", "getTmin");
        return (v != null) ? v : numberByKeywords(o, "tn", "tmin", "temperaturemin", "min");
    }

    private Double rr(Observation o) {
        Double v = numberSmart(o, "getRr", "getPluie", "getPrecipitations", "getPrecipitation", "getRain");
        return (v != null) ? v : numberByKeywords(o, "rr", "pluie", "precip", "precipitation", "rain", "cumuls");
    }

    private Double nbCanicule(Observation o) {
        Double v = numberSmart(o, "getNbjtx35", "getNbJTx35", "getNbJoursTx35", "getNbJoursCanicule");
        return (v != null) ? v : numberByKeywords(o, "nbjtx35", "tx35", "canicule", "jourstx35");
    }

    private Double nbGel(Observation o) {
        Double v = numberSmart(o, "getNbjgelee", "getNbJoursGelee", "getNbJoursGel");
        return (v != null) ? v : numberByKeywords(o, "nbjgelee", "gelee", "gel", "joursgel");
    }


}
