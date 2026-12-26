public class Main {
    public static void main(String[] args) {
        Simulation simulation = new Simulation();
        simulation.run();

        MoneyService moneyService = new MoneyService(simulation.getVisits());

        System.out.println("Симуляция завершена. Записей в журнале: " + simulation.getLog().size());
        System.out.println("Всего визитов: " + simulation.getVisits().size());
        System.out.println("Сформировано чеков (> 30 мин): " + moneyService.generateInvoices().size());

        if (!simulation.getVisits().isEmpty()) {
            System.out.println("Пример номера авто: " + simulation.getVisits().get(0).number());
        }

        Menu menu = new Menu(simulation.getVisits());
        menu.run();
    }
}