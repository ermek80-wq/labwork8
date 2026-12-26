import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.DoubleSummaryStatistics;

public class Menu {
    private Scanner scanner = new Scanner(System.in);
    private ParkingStatistics statistics;
    private CarQueries queries;
    private MoneyService moneyService;
    private Histogram histogram = new Histogram();
    private LocalDate start = LocalDate.of(2026, 1, 1);

    public Menu(List<Visit> visits) {
        statistics = new ParkingStatistics(visits);
        queries = new CarQueries(visits);
        moneyService = new MoneyService(visits);
    }

    public void run() {
        int choice = -1;

        do {
            System.out.println("\n------ Парковка ------");
            System.out.println("1. Заработок за день");
            System.out.println("2. Статистика заработка");
            System.out.println("3. Топ 10 машин");
            System.out.println("4. Машины стоявшие меньше 30 минут");
            System.out.println("5. Загруженность парковки");
            System.out.println("6. Машины за день");
            System.out.println("7. Машины за час");
            System.out.println("8. Поиск по номеру машины");
            System.out.println("9. Гистограмма занятых мест");
            System.out.println("10. Гистограмма заработка");
            System.out.println("11. Гистограмма коротких стоянок");
            System.out.println("12. Первые 10 чеков");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        System.out.printf("Заработок: $%.2f%n", moneyService.getEarningsForDay(readDay()));
                        break;

                    case 2:
                        DoubleSummaryStatistics stats = moneyService.getDailyEarningsStats();

                        System.out.printf("Минимум: $%.2f%n", stats.getMin());
                        System.out.printf("Среднее: $%.2f%n", stats.getAverage());
                        System.out.printf("Максимум: $%.2f%n", stats.getMax());
                        break;

                    case 3:
                        moneyService.getTop10LongestParkedCars().forEach(e -> System.out.println(e.getKey() + " - " + e.getValue() + " мин."));
                        break;

                    case 4:
                        System.out.println("Количество машин: " + statistics.shortVisits(readDay()));
                        break;

                    case 5:
                        System.out.printf("Загруженность: %.2f%%%n", statistics.occupancyPercent(readDay()));
                        break;

                    case 6:
                        System.out.println(queries.carsByDay(readDay()));
                        break;

                    case 7:
                        LocalDate day = readDay();

                        System.out.print("Введите час: ");
                        int hour = Integer.parseInt(scanner.nextLine());

                        if (hour < 0 || hour > 23) {
                            System.out.println("Неверный час");
                            break;
                        }

                        System.out.println(queries.carsByHour(day, hour));
                        break;

                    case 8:
                        System.out.print("Номер машины: ");
                        String number = scanner.nextLine().toUpperCase();

                        queries.daysByNumber(number).forEach(d -> System.out.println(d));
                        break;

                    case 9:
                        double[] places = new double[30];

                        for (int i = 0; i < 30; i++) {
                            places[i] = statistics.averageOccupiedPlaces(start.plusDays(i));
                        }

                        histogram.draw("Среднее количество занятых мест", places);
                        break;

                    case 10:
                        double[] money = new double[30];

                        for (int i = 0; i < 30; i++) {
                            money[i] = moneyService.getEarningsForDay(start.plusDays(i));
                        }

                        histogram.draw("Заработок за каждый день", money);
                        break;

                    case 11:
                        double[] cars = new double[30];

                        for (int i = 0; i < 30; i++) {
                            cars[i] = statistics.shortVisits(start.plusDays(i));
                        }

                        histogram.draw("Стоянки меньше 30 минут", cars);
                        break;

                    case 12:
                        moneyService.generateInvoices().stream().limit(10).forEach(s -> System.out.println(s));
                        break;

                    case 0:
                        System.out.println("Выход");
                        break;

                    default:
                        System.out.println("Неверный выбор");
                }

            } catch (NumberFormatException e) {
                System.out.println("Введите корректное число");
            } catch (ParkingException e) {
                System.out.println(e.getMessage());
            }

        } while (choice != 0);
    }

    private LocalDate readDay() {
        System.out.print("Введите день от 1 до 30: ");
        int day = Integer.parseInt(scanner.nextLine());

        while (day < 1 || day > 30) {
            System.out.print("Введите день заново: ");
            day = Integer.parseInt(scanner.nextLine());
        }

        return start.plusDays(day - 1);
    }
}