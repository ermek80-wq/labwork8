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

    public Set<String> carsByDay(LocalDate day) throws ParkingException {
        if (day == null) {
            throw new ParkingException("Дата не может быть пустой.");
        }
        return carsBetween(day.atTime(0, 0), day.plusDays(1).atTime(0, 0));
    }

    public Set<String> carsByHour(LocalDate day, int hour) throws ParkingException {
        if (day == null) {
            throw new ParkingException("Дата не может быть пустой.");
        }
        if (hour < 0 || hour > 23) {
            throw new ParkingException("Час должен быть в диапазоне от 0 до 23.");
        }
        LocalDateTime from = day.atTime(hour, 0);
        return carsBetween(from, from.plusHours(1));
    }

    public Set<String> carsBetween(LocalDateTime from, LocalDateTime to) {
        Set<String> result = new TreeSet<>();
        for (Visit v : visits) {
            if (v.entry().compareTo(to) < 0 && v.exit().compareTo(from) > 0) {
                result.add(v.number());
            }
        }
        return result;
    }

    public Set<LocalDate> daysByNumber(String number) throws ParkingException {
        if (number == null || number.isBlank()) {
            throw new ParkingException("Номер машины не может быть пустым.");
        }
        Set<LocalDate> days = new TreeSet<>();
        for (Visit v : visits) {
            if (v.number().equalsIgnoreCase(number.trim())) {
                LocalDate day = v.entry().toLocalDate();
                LocalDate last = v.exit().minusMinutes(1).toLocalDate();
                while (day.compareTo(last) <= 0) {
                    days.add(day);
                    day = day.plusDays(1);
                }
            }
        }
        return days;
    }
}
