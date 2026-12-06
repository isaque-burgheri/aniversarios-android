package br.com.aniversarios;

import android.content.Context;
import android.widget.FrameLayout;
import android.widget.RemoteViews;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.time.LocalDate;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

// Aplica de verdade os RemoteViews do widget (como o launcher faz) para pegar erros de inflar.
@RunWith(AndroidJUnit4.class)
public class WidgetRenderTest {
 @Test public void widgetAndRowsApply() throws Throwable {
  Context c = InstrumentationRegistry.getInstrumentation().getTargetContext();
  LocalDate today = LocalDate.now();
  JSONArray people = new JSONArray()
      .put(new JSONObject().put("name", "Hoje").put("date", today.minusYears(30).toString()))
      .put(new JSONObject().put("name", "Amanhã").put("date", today.minusYears(20).plusDays(1).toString()))
      .put(new JSONObject().put("name", "Outro").put("date", "1994-05-20"))
      .put(new JSONObject().put("name", "Ruim").put("date", "x"));
  c.getSharedPreferences("birthdays", 0).edit().putString("people", people.toString()).commit();
  final Throwable[] error = new Throwable[1];
  InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
   try {
    RemoteViews widget = BirthdayWidget.build(c, 1);
    widget.apply(c, new FrameLayout(c));
    int soonest = BirthdayWidget.soonest(people, today);
    for (int n = 0; n < people.length(); n++)
     BirthdayWidget.row(c, people.optJSONObject(n), today, soonest).apply(c, new FrameLayout(c));
   } catch (Throwable t) { error[0] = t; }
  });
  if (error[0] != null) throw error[0];
 }
}
