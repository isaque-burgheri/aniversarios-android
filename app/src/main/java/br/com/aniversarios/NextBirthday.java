package br.com.aniversarios;

import java.time.LocalDate;
import java.time.MonthDay;
import java.time.temporal.ChronoUnit;

// Dias até o próximo aniversário. 29/02 comemora em 28/02 nos anos não bissextos.
final class NextBirthday {
 private NextBirthday() {}

 static int daysUntil(LocalDate birth, LocalDate today) {
  LocalDate next = MonthDay.from(birth).atYear(today.getYear());
  if (next.isBefore(today)) next = MonthDay.from(birth).atYear(today.getYear() + 1);
  return (int) ChronoUnit.DAYS.between(today, next);
 }

 static String label(int days) {
  if (days == 0) return "🎂 Hoje é o aniversário!";
  if (days == 1) return "Amanhã";
  return "Faltam " + days + " dias";
 }
}
