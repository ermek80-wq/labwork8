import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class MoneyService {
    private final List<Visit> visits;

    public MoneyService(List<Visit> visits) {
        this.visits = visits;
    }

    public int getPaidMinutes(Visit visit) {
        int paidMinutes = 0;
        LocalDateTime current = visit.entry();
        while (current.isBefore(visit.exit())) {
            int hour = current.getHour();
            if (hour >= 9 && hour < 21) {
                paidMinutes += 5;
            }
            current = current.plusMinutes(5);
        }
        return paidMinutes;
    }

    public long getTotalMinutes(Visit visit) {
        return Duration.between(visit.entry(), visit.exit()).toMinutes();
    }

    public int calculateVisitCostCents(Visit visit) {
        if (getTotalMinutes(visit) <= 30) {
            return 0;
        }
        return (getPaidMinutes(visit) / 5) * 10;
    }

    public List<String> generateInvoices() {
        return visits.stream()
                .filter(v -> getTotalMinutes(v) > 30)
                .map(v -> String.format("ЧЕК | Авто: %s | Въезд: %s | Выезд: %s | Сумма: $%.2f",
                        v.number(), v.entry(), v.exit(), calculateVisitCostCents(v) / 100.0))
                .collect(Collectors.toList());
    }

    public double getEarningsForDay(LocalDate date) throws ParkingException {
        if (date == null) {
            throw new ParkingException("Дата не может быть пустой.");
        }
        return visits.stream()
                .filter(v -> v.exit().toLocalDate().equals(date))
                .mapToDouble(v -> calculateVisitCostCents(v) / 100.0)
                .sum();
    }

    public DoubleSummaryStatistics getDailyEarningsStats() {
        Map<LocalDate, Double> earningsByDay = visits.stream()
                .collect(Collectors.groupingBy(
                        v -> v.exit().toLocalDate(),
                        Collectors.summingDouble(v -> calculateVisitCostCents(v) / 100.0)
                ));

        return earningsByDay.values().stream()
                .mapToDouble(Double::doubleValue)
                .summaryStatistics();
    }

    public List<Map.Entry<String, Long>> getTop10LongestParkedCars() {
        Map<String, Long> totalTimeByCar = visits.stream()
                .collect(Collectors.groupingBy(
                        Visit::number,
                        Collectors.summingLong(this::getTotalMinutes)
                ));

        return totalTimeByCar.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());
    }
}

