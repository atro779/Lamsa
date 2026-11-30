package com.lamsa.mobile.agent

import com.lamsa.mobile.chat.ConversationSearch
import com.lamsa.mobile.memory.InMemoryMemoryStore
import com.lamsa.mobile.model.ToolSpec
import com.lamsa.mobile.phone.AlarmSource
import com.lamsa.mobile.phone.AlarmTool
import com.lamsa.mobile.phone.CalendarSource
import com.lamsa.mobile.phone.CalendarTool
import com.lamsa.mobile.phone.CallLogSource
import com.lamsa.mobile.phone.CallLogTool
import com.lamsa.mobile.phone.CallSource
import com.lamsa.mobile.phone.CallTool
import com.lamsa.mobile.phone.ContactAdder
import com.lamsa.mobile.phone.ContactWriter
import com.lamsa.mobile.phone.ContactsSource
import com.lamsa.mobile.phone.ContactsTool
import com.lamsa.mobile.phone.ControlsSource
import com.lamsa.mobile.phone.ControlsTool
import com.lamsa.mobile.phone.LocationSource
import com.lamsa.mobile.phone.LocationTool
import com.lamsa.mobile.phone.NotificationSource
import com.lamsa.mobile.phone.NotificationTool
import com.lamsa.mobile.phone.PhotoSource
import com.lamsa.mobile.phone.PhotosTool
import com.lamsa.mobile.phone.PlaceSearch
import com.lamsa.mobile.phone.RecipientResolver
import com.lamsa.mobile.phone.SmsSource
import com.lamsa.mobile.phone.SmsTool
import com.lamsa.mobile.routine.ReminderScheduler
import com.lamsa.mobile.screen.ScreenSnapshot
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.lang.reflect.Proxy
import java.security.MessageDigest

/**
 * Pins the tool list the model sees: names, order, descriptions and schemas. They are part of the prompt and
 * its cache, so a refactor of how tools are declared must not change a byte of them. When a tool really
 * changes, update the expected names and hashes here on purpose.
 */
class ToolSpecsPinTest {
    /** A source that is never called: the tools are only built so that their specs are offered. */
    private inline fun <reified T> stub(): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, _, _ -> null } as T

    private fun device() = FakeDeviceController(listOf(ScreenSnapshot("com.app", 1080, 2400, emptyList())))

    private val connector = object : ConnectorTools {
        override val specs = listOf(ToolSpec("mcp__notion__search", "Search", JsonObject(emptyMap())))
        override fun handles(name: String) = name == "mcp__notion__search"
        override suspend fun call(name: String, args: JsonObject, gate: UserGate) = ToolResult("", null, null, null)
    }

    /** Every optional part present: the longest tool list a run can have. */
    private fun full() = ToolExecutor(
        device(), FakeUserGate(),
        memory = MemoryAccess(InMemoryMemoryStore(), ConversationSearch { _, _, _ -> emptyList() }),
        phone = PhoneAccess(
            LocationTool(stub<LocationSource>()), stub<PlaceSearch>(), stub<ReminderScheduler>(),
            contacts = ContactsTool(stub<ContactsSource>()),
            calendar = CalendarTool(stub<CalendarSource>()) { emptyList() },
            alarms = AlarmTool(stub<AlarmSource>()),
            photos = PhotosTool(stub<PhotoSource>(), null, { emptyList() }),
            calls = CallTool(stub<CallSource>(), RecipientResolver(stub<ContactsSource>())),
            controls = ControlsTool(stub<ControlsSource>()),
            callLog = CallLogTool(stub<CallLogSource>()),
            contactAdder = ContactAdder(stub<ContactWriter>()),
        ),
        connectors = connector,
        messaging = MessagingAccess(NotificationTool(stub<NotificationSource>()), SmsTool(stub<SmsSource>())),
        routines = RoutineAccess(null, null),
    )

    private fun hash(specs: List<ToolSpec>): String {
        val text = specs.joinToString("\u0002") { "${it.name}\u0001${it.description}\u0001${it.parameters}" }
        return MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    @Test fun fullToolListIsPinned() {
        val specs = full().specs
        assertEquals(FULL_NAMES, specs.map { it.name })
        assertEquals(FULL_HASH, hash(specs))
    }

    @Test fun noToolTellsTheModelToWriteKorean() {
        for (s in full().specs) assertFalse(s.name, "${s.description}${s.parameters}".contains("in Korean"))
    }

    @Test fun bareToolListIsPinned() {
        val specs = ToolExecutor(device(), FakeUserGate()).specs
        assertEquals(BARE_NAMES, specs.map { it.name })
        assertEquals(BARE_HASH, hash(specs))
    }

    private companion object {
        val BARE_NAMES = listOf(
            "tap", "long_press", "type_text", "scroll", "swipe", "pinch", "rotate", "two_finger_swipe", "press_key", "open_app", "open_uri", "list_apps",
            "screenshot", "wait", "batch", "delegate", "get_screen",
            "list_dir", "search_files", "file_info", "mkdir", "move_file", "move_files", "copy_file", "rename_file", "trash_files",
            "ask_user", "hand_to_user", "open_route", "show_card", "finish", "update_plan",
        )
        val FULL_NAMES = listOf(
            "tap", "long_press", "type_text", "scroll", "swipe", "pinch", "rotate", "two_finger_swipe", "press_key", "open_app", "open_uri", "list_apps",
            "screenshot", "wait", "batch", "delegate", "get_screen",
            "list_dir", "search_files", "file_info", "mkdir", "move_file", "move_files", "copy_file", "rename_file", "trash_files",
            "ask_user", "hand_to_user",
            "remember", "forget", "recall", "search_conversations",
            "get_location", "geocode", "open_route", "remind_at", "find_contact", "call", "calendar_list", "calendar_add",
            "next_alarm", "set_alarm", "set_timer", "photos_find", "photos_look", "photos_album", "set_wallpaper",
            "make_routine", "show_card", "finish",
            "notifications_recent", "dismiss_notifications", "sms_search", "send_sms",
            "update_plan",
            "flashlight", "set_volume", "media_control", "device_status", "recent_calls", "add_contact",
            "mcp__notion__search",
        )
        const val BARE_HASH = "7f012a24c8da94348618c600595eafca67c4f84e1fe120e2da9a261d3cbe2a7f"
        const val FULL_HASH = "fcfa521b0b8ea6b674d0da5c80f76e29db38c72b111936ab1f90383b48ce1603"
    }
}
