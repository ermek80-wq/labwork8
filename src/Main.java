import java.time.LocalDate;
import java.util.Scanner;
import java.time.LocalDate;
import java.util.DoubleSummaryStatistics;
import java.util.Scanner;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        Simulation simulation = new Simulation();
        simulation.run();

        CarQueries queries = new CarQueries(simulation.getVisits());
        MoneyService moneyService = new MoneyService(simulation.getVisits());

        System.out.println("Симуляция завершена. Записей в журнале: " + simulation.getLog().size());
        System.out.println("Всего визитов: " + simulation.getVisits().size());
        System.out.println("Сформировано чеков (> 30 мин): " + moneyService.generateInvoices().size());
        if (!simulation.getVisits().isEmpty()) {
            System.out.println("Пример номера авто: " + simulation.getVisits().get(0).number());
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n--- ОБЩЕЕ МЕНЮ ЗАПРОСОВ ---");
            System.out.println("1. [Часть 1] Машины на парковке за день");
            System.out.println("2. [Часть 1] Машины на парковке за определенный час");
            System.out.println("3. [Часть 1] Все дни посещения по номеру машины");
            System.out.println("4. [Часть 2] Заработок за выбранный день");
            System.out.println("5. [Часть 2] Минимум, среднее и максимум заработка за период");
            System.out.println("6. [Часть 2] Топ-10 машин, стоявших дольше всех");
            System.out.println("7. [Часть 2] Показать первые 10 чеков оплаты");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Введите день января 2026 (5-31): ");
                        int dayOfMonth = Integer.parseInt(scanner.nextLine());
                        LocalDate date = LocalDate.of(2026, 1, dayOfMonth);
                        Set<String> cars = queries.carsByDay(date);
                        System.out.println("Машины за " + date + " (" + cars.size() + " шт.): " + cars);
                    }
                    case "2" -> {
                        System.out.print("Введите день января 2026 (5-31): ");
                        int dayOfMonth = Integer.parseInt(scanner.nextLine());
                        System.out.print("Введите час (0-23): ");
                        int hour = Integer.parseInt(scanner.nextLine());
                        LocalDate date = LocalDate.of(2026, 1, dayOfMonth);
                        Set<String> cars = queries.carsByHour(date, hour);
                        System.out.println("Машины с " + hour + ":00 (" + cars.size() + " шт.): " + cars);
                    }
                    case "3" -> {
                        System.out.print("Введите номер машины: ");
                        String number = scanner.nextLine();
                        Set<LocalDate> days = queries.daysByNumber(number);
                        System.out.println("Дни посещения: " + (days.isEmpty() ? "машина не найдена" : days));
                    }
                    case "4" -> {
                        System.out.print("Введите день января 2026 (5-31): ");
                        int dayOfMonth = Integer.parseInt(scanner.nextLine());
                        LocalDate date = LocalDate.of(2026, 1, dayOfMonth);
                        System.out.printf("Заработок за %s: $%.2f%n", date, moneyService.getEarningsForDay(date));
                    }
                    case "5" -> {
                        DoubleSummaryStatistics stats = moneyService.getDailyEarningsStats();
                        System.out.printf("Заработок за период -> Мин: $%.2f | Средний: $%.2f | Макс: $%.2f%n",
                                stats.getMin(), stats.getAverage(), stats.getMax());
                    }
                    case "6" -> {
                        System.out.println("Топ-10 машин по времени на парковке:");
                        moneyService.getTop10LongestParkedCars().forEach(entry ->
                                System.out.printf("Авто %s — %d мин.%n", entry.getKey(), entry.getValue()));
                    }
                    case "7" -> {
                        System.out.println("Первые 10 сформированных чеков:");
                        moneyService.generateInvoices().stream().limit(10).forEach(System.out::println);
                    }
                    case "0" -> running = false;
                    default -> System.out.println("Неизвестная команда.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите корректное число.");
            } catch (java.time.DateTimeException e) {
                System.out.println("Ошибка: некорректный день месяца.");
            } catch (ParkingException e) {
                System.out.println("Ошибка запроса: " + e.getMessage());
            }
        }
    }
}

