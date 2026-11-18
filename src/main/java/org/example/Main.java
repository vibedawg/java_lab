package org.example;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BookDAO dao = new BookDAO();

        while (true) {
            System.out.println("\n--- Кітапхана ---");
            System.out.println("1. Кітап қосу");
            System.out.println("2. Барлық кітаптарды көрсету");
            System.out.println("3. Атауы бойынша іздеу");
            System.out.println("4. Дана санын өзгерту");
            System.out.println("5. Кітапты жою");
            System.out.println("0. Шығу");
            System.out.print("Таңдаңыз: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Атауы: ");
                        String title = sc.nextLine();
                        System.out.print("Автор ID: ");
                        int authorId = Integer.parseInt(sc.nextLine());
                        System.out.print("Жылы: ");
                        int year = Integer.parseInt(sc.nextLine());
                        System.out.print("Дана саны: ");
                        int copies = Integer.parseInt(sc.nextLine());
                        dao.addBook(title, authorId, year, copies);
                    }
                    case "2" -> dao.showAll();
                    case "3" -> {
                        System.out.print("Атауы: ");
                        dao.searchByTitle(sc.nextLine());
                    }
                    case "4" -> {
                        System.out.print("Кітап ID: ");
                        int id = Integer.parseInt(sc.nextLine());
                        System.out.print("Жаңа дана саны: ");
                        int copies = Integer.parseInt(sc.nextLine());
                        dao.updateCopies(id, copies);
                    }
                    case "5" -> {
                        System.out.print("Кітап ID: ");
                        dao.deleteBook(Integer.parseInt(sc.nextLine()));
                    }
                    case "0" -> {
                        System.out.println("Сау болыңыз!");
                        return;
                    }
                    default -> System.out.println("Қате таңдау!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Сан енгізіңіз!");
            }
        }
    }
}