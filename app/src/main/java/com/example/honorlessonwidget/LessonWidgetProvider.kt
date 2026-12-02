
package com.example.honorlessonwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.util.Calendar

class LessonWidgetProvider : AppWidgetProvider() {

    data class Lesson(
        val start: String,
        val end: String,
        val name: String,
        val room: String
    )

    private fun time(value: String): Int {
        val parts = value.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }

    private fun schedule(day: Int): List<Lesson> {
        val gym = "Спортзал"
        return when (day) {
            Calendar.MONDAY -> listOf(
                Lesson("09:25", "10:10", "Физкультура", gym),
                Lesson("10:30", "11:15", "История", "34"),
                Lesson("11:25", "12:10", "Литература", "18"),
                Lesson("12:20", "13:05", "Алгебра", "29"),
                Lesson("13:25", "14:10", "Русский язык", "18"),
                Lesson("14:20", "15:05", "Физика", "10")
            )
            Calendar.TUESDAY -> listOf(
                Lesson("08:30", "09:15", "Теория вероятностей и статистика", "29"),
                Lesson("09:25", "10:10", "Обществознание", "34"),
                Lesson("10:30", "11:15", "Биология", "37"),
                Lesson("11:25", "12:10", "Литература", "18"),
                Lesson("12:20", "13:05", "Химия", "39"),
                Lesson("13:25", "14:10", "Физика", "41")
            )
            Calendar.WEDNESDAY -> listOf(
                Lesson("08:30", "09:15", "Английский язык", "11"),
                Lesson("09:25", "10:10", "Основы безопасности и защиты Родины", "26"),
                Lesson("10:30", "11:15", "Физика", "10"),
                Lesson("11:25", "12:10", "Русский язык", "18"),
                Lesson("12:20", "13:05", "Алгебра", "29"),
                Lesson("13:25", "14:10", "История", "34"),
                Lesson("14:20", "15:05", "Геометрия", "29")
            )
            Calendar.THURSDAY -> listOf(
                Lesson("08:30", "09:15", "Информатика", "20"),
                Lesson("09:25", "10:10", "Технология", "18"),
                Lesson("10:30", "11:15", "Биология", "37"),
                Lesson("11:25", "12:10", "Русский язык", "18"),
                Lesson("12:20", "13:05", "География", "30"),
                Lesson("13:25", "14:10", "Геометрия", "29"),
                Lesson("14:20", "15:05", "Английский язык", "11"),
                Lesson("15:15", "16:00", "Россия — мои горизонты", "12")
            )
            Calendar.FRIDAY -> listOf(
                Lesson("08:30", "09:15", "География", "30"),
                Lesson("09:25", "10:10", "Физкультура", gym),
                Lesson("10:30", "11:15", "Алгебра", "29"),
                Lesson("11:25", "12:10", "Русский язык", "18"),
                Lesson("12:20", "13:05", "Химия", "39"),
                Lesson("13:25", "14:10", "Английский язык", "11"),
                Lesson("14:20", "15:05", "Литература", "18")
            )
            else -> emptyList()
        }
    }

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        val calendar = Calendar.getInstance()
        val day = calendar.get(Calendar.DAY_OF_WEEK)
        val now = calendar.get(Calendar.HOUR_OF_DAY) * 60 +
                calendar.get(Calendar.MINUTE)

        val lessons = schedule(day)
        val current = lessons.firstOrNull {
            now >= time(it.start) && now < time(it.end)
        }
        val next = lessons.firstOrNull {
            now < time(it.start)
        }

        val views = RemoteViews(
            context.packageName,
            R.layout.widget_lesson
        )

        when {
            current != null -> {
                views.setTextViewText(R.id.lesson_label, "СЕЙЧАС ИДЁТ")
                views.setTextViewText(R.id.lesson_name, current.name)
                views.setTextViewText(
                    R.id.lesson_time,
                    "${current.start} — ${current.end}"
                )
                views.setTextViewText(
                    R.id.lesson_room,
                    "Кабинет: ${current.room}"
                )
            }
            next != null -> {
                views.setTextViewText(R.id.lesson_label, "СЛЕДУЮЩИЙ УРОК")
                views.setTextViewText(R.id.lesson_name, next.name)
                views.setTextViewText(
                    R.id.lesson_time,
                    "${next.start} — ${next.end}"
                )
                views.setTextViewText(
                    R.id.lesson_room,
                    "Кабинет: ${next.room}"
                )
            }
            lessons.isEmpty() -> {
                views.setTextViewText(R.id.lesson_label, "РАСПИСАНИЕ")
                views.setTextViewText(R.id.lesson_name, "Сегодня уроков нет")
                views.setTextViewText(R.id.lesson_time, "")
                views.setTextViewText(R.id.lesson_room, "")
            }
            else -> {
                views.setTextViewText(R.id.lesson_label, "УРОКИ ЗАКОНЧИЛИСЬ")
                views.setTextViewText(R.id.lesson_name, "Можно отдыхать")
                views.setTextViewText(R.id.lesson_time, "")
                views.setTextViewText(R.id.lesson_room, "")
            }
        }

        for (id in ids) {
            manager.updateAppWidget(id, views)
        }
    }
}
