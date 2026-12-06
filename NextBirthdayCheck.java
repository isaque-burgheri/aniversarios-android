package br.com.aniversarios;

import java.time.LocalDate;

public class NextBirthdayCheck {
 public static void main(String[] args) {
  LocalDate today = LocalDate.of(2026, 12, 6);
  eq(NextBirthday.daysUntil(LocalDate.of(1990, 12, 6), today), 0);
  eq(NextBirthday.daysUntil(LocalDate.of(1990, 12, 7), today), 1);
  eq(NextBirthday.daysUntil(LocalDate.of(1990, 12, 5), today), 364);
  eq(NextBirthday.daysUntil(LocalDate.of(1994, 5, 20), today), 165);
  eq(NextBirthday.daysUntil(LocalDate.of(1990, 1, 1), today), 26);
  eq(NextBirthday.daysUntil(LocalDate.of(2000, 2, 29), LocalDate.of(2026, 2, 27)), 1);
  eq(NextBirthday.daysUntil(LocalDate.of(2000, 2, 29), LocalDate.of(2026, 3, 1)), 364);
  eq(NextBirthday.daysUntil(LocalDate.of(2000, 2, 29), LocalDate.of(2027, 12, 31)), 60);
  if (!NextBirthday.label(0).contains("Hoje") || !NextBirthday.label(1).equals("Amanhã")
      || !NextBirthday.label(5).equals("Faltam 5 dias")) throw new AssertionError("label");
  System.out.println("Contagem validada: hoje, amanhã, virada de ano e 29/02.");
 }
 static void eq(int actual, int expected) {
  if (actual != expected) throw new AssertionError(actual + " != " + expected);
 }
}
