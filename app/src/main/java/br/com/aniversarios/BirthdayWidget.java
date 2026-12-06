package br.com.aniversarios;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class BirthdayWidget extends AppWidgetProvider {
 static final String TOGGLE_ORDER = "br.com.aniversarios.TOGGLE_ORDER";
 static final String REFRESH = "br.com.aniversarios.REFRESH";
 static void refresh(Context c) {
  AppWidgetManager m = AppWidgetManager.getInstance(c);
  for (int id : m.getAppWidgetIds(new ComponentName(c, BirthdayWidget.class))) render(c, m, id);
 }
 @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
  for (int id : ids) render(c, m, id);
 }
 @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle b) {
  render(c, m, id);
 }
 @Override public void onReceive(Context c, Intent i) {
  super.onReceive(c, i);
  String action = i.getAction();
  if (TOGGLE_ORDER.equals(action)) {
   Store.toggleOrder(c);
   return;
  }
  if (REFRESH.equals(action) || Intent.ACTION_DATE_CHANGED.equals(action)
      || Intent.ACTION_TIME_CHANGED.equals(action) || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
      || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) refresh(c);
 }
 static final int NONE = -1;
 // Menor número de dias até um aniversário entre os cadastros válidos, ou NONE.
 static int soonest(JSONArray people, LocalDate today) {
  int best = NONE;
  for (int n = 0; n < people.length(); n++) {
   JSONObject person = people.optJSONObject(n);
   if (person == null) continue;
   try {
    int d = NextBirthday.daysUntil(LocalDate.parse(person.getString("date")), today);
    if (best == NONE || d < best) best = d;
   } catch (Exception ignored) {}
  }
  return best;
 }
 // Nomes de quem faz aniversário primeiro (pode haver empate).
 static String soonestNames(JSONArray people, LocalDate today, int soonest) {
  List<String> names = new ArrayList<>();
  for (int n = 0; n < people.length(); n++) {
   JSONObject person = people.optJSONObject(n);
   if (person == null) continue;
   try {
    if (NextBirthday.daysUntil(LocalDate.parse(person.getString("date")), today) == soonest)
     names.add(person.optString("name"));
   } catch (Exception ignored) {}
  }
  return String.join(", ", names);
 }
 static RemoteViews row(Context c, JSONObject person, LocalDate today, int soonest) {
  RemoteViews r = new RemoteViews(c.getPackageName(), R.layout.row);
  r.setTextViewText(R.id.name, person.optString("name"));
  int highlight = 0;
  try {
   LocalDate birth = LocalDate.parse(person.getString("date"));
   r.setTextViewText(R.id.age, Age.between(birth, today));
   r.setTextViewText(R.id.date, birth.format(DateTimeFormatter.ofPattern("dd/MM/uuuu")));
   int days = NextBirthday.daysUntil(birth, today);
   r.setTextViewText(R.id.countdown, NextBirthday.label(days));
   r.setViewVisibility(R.id.countdown, android.view.View.VISIBLE);
   if (days == 0) highlight = R.drawable.highlight_today;
   else if (days == soonest) highlight = R.drawable.highlight_next;
   r.setTextColor(R.id.countdown, days == 0 ? 0xFFFFD54F : (highlight != 0 ? 0xFFFFFFFF : 0xBBFFFFFF));
  } catch (Exception e) {
   r.setTextViewText(R.id.age, "Confira a data no aplicativo");
   r.setTextViewText(R.id.date, "");
   r.setViewVisibility(R.id.countdown, android.view.View.GONE);
  }
  r.setInt(R.id.person, "setBackgroundResource", highlight);
  r.setOnClickFillInIntent(R.id.person, new Intent());
  return r;
 }
 static void render(Context c, AppWidgetManager m, int id) {
  m.updateAppWidget(id, build(c, id));
  if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) m.notifyAppWidgetViewDataChanged(id, R.id.rows);
 }
 static RemoteViews build(Context c, int id) {
  RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
  LocalDate today = LocalDate.now();
  v.setTextViewText(R.id.header, "Aniversários · " + today.format(DateTimeFormatter.ofPattern("dd/MM")));
  JSONArray people = Store.sorted(c);
  int soonest = soonest(people, today);
  if (soonest == NONE) {
   v.setViewVisibility(R.id.next, android.view.View.GONE);
  } else {
   String who = soonestNames(people, today, soonest);
   v.setTextViewText(R.id.next, soonest == 0 ? "🎂 Hoje: " + who
       : "Próximo: " + who + " · " + NextBirthday.label(soonest).toLowerCase());
   v.setTextColor(R.id.next, soonest == 0 ? 0xFFFFD54F : 0xFFFFFFFF);
   v.setViewVisibility(R.id.next, android.view.View.VISIBLE);
  }
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
   RemoteViews.RemoteCollectionItems.Builder items = new RemoteViews.RemoteCollectionItems.Builder()
       .setHasStableIds(false).setViewTypeCount(1);
   for (int n = 0; n < people.length(); n++) {
    JSONObject person = people.optJSONObject(n);
    if (person != null) items.addItem(n, row(c, person, today, soonest));
   }
   v.setRemoteAdapter(R.id.rows, items.build());
  } else {
   Intent adapter = new Intent(c, BirthdayListService.class);
   adapter.setData(Uri.parse("birthdays://widget/" + id));
   v.setRemoteAdapter(R.id.rows, adapter);
  }
  v.setEmptyView(R.id.rows, R.id.empty);
  Intent activity = new Intent(c, MainActivity.class);
  PendingIntent open = PendingIntent.getActivity(c, 0, activity,
      PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
  v.setOnClickPendingIntent(R.id.manage, open);
  v.setOnClickPendingIntent(R.id.header, open);
  int mutable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_MUTABLE : 0;
  v.setPendingIntentTemplate(R.id.rows, PendingIntent.getActivity(c, 1, activity,
      mutable | PendingIntent.FLAG_UPDATE_CURRENT));
  Intent refresh = new Intent(c, BirthdayWidget.class).setAction(REFRESH);
  v.setOnClickPendingIntent(R.id.refresh, PendingIntent.getBroadcast(c, 0, refresh,
      PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
  v.setTextViewText(R.id.order, Store.byBirthday(c) ? "↕ Data" : "↕ Idade");
  v.setContentDescription(R.id.order, Store.byBirthday(c)
      ? "Ordem por mês e dia. Toque para mostrar mais velhos primeiro."
      : "Mais velhos primeiro. Toque para ordenar por mês e dia.");
  Intent order = new Intent(c, BirthdayWidget.class).setAction(TOGGLE_ORDER);
  v.setOnClickPendingIntent(R.id.order, PendingIntent.getBroadcast(c, 2, order,
      PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
  return v;
 }
}
