package org.example;

import java.util.Scanner;

public class Main2 {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Geben Sie die erste Zahl ein:");
        int zahl1 = scanner.nextInt();

        System.out.println("Geben Sie den Operator ein (+, -, *, /):");
        String operator = scanner.next();

        System.out.println("Geben Sie die zweite Zahl ein:");
        int zahl2 = scanner.nextInt();

        switch (operator) {
            case "+":
                System.out.println("Ergebnis: " + (zahl1 + zahl2));
                break;
            case "-":
                System.out.println("Ergebnis: " + (zahl1 - zahl2));
                break;
            case "*":
                System.out.println("Ergebnis: " + (zahl1 * zahl2));
                break;
            case "/":
                if (zahl2 != 0) {
                    System.out.println("Ergebnis: " + (zahl1 / zahl2));
                } else {
                    System.out.println("Fehler: Division durch Null ist nicht erlaubt!");
                }
                break;
            default:
                System.out.println("Ungültiger Operator!");
                break;
        }

        scanner.close();
    }
}
