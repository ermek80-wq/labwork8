import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class CarQueries {
    private List<Visit> visits;

    public CarQueries(List<Visit> visits) {
        this.visits = visits;
    }

    public Set<String> carsByDay(LocalDate day){  // Возвращает номера машин, которые были на парковке за выбранный день
        return carsBetween(day.atTime(0,0),day.plusDays(1).atTime(0,0));
    }

    public Set<String> carsByHour(LocalDate day , int hour){  // Возвращает номера машин, которые были на парковке за выбранный час
        LocalDateTime from = day.atTime(hour,0);
        return carsBetween(from, from.plusHours(1));
    }

    public Set<String> carsBetween(LocalDateTime from, LocalDateTime to){  // Ищет машины, стоявшие на парковке между from и to  Используется в carsByDay и carsByHour
        Set<String> result = new TreeSet<>();
        for (Visit v : visits){
            if (v.entry().compareTo(to) < 0 && v.exit().compareTo(from) > 0){
                result.add(v.number());
            }
        }
        return result;
    }

    public Set<LocalDate> daysByNumber( String number){  // По номеру машины возвращает все дни, когда она была на парковке
        Set<LocalDate> days = new TreeSet<>();
        for (Visit v : visits){
            if (v.number().equals(number)) {
                LocalDate day = v.entry().toLocalDate();
                LocalDate last = v.exit().minusMinutes(1).toLocalDate();
                while (day.compareTo(last) <= 0){
                    days.add(day);
                    day = day.plusDays(1);
                }
            }
        }
        return days;
    }

}
