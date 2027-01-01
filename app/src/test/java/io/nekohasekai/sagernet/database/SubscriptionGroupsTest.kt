package io.nekohasekai.sagernet.database

import android.app.Application
import androidx.room.Room
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SubscriptionGroupsTest {
    private lateinit var db: SagerDatabase
    private val groups get() = db.groupDao()
    private val url = "https://example.invalid/sub"

    @Before fun start() {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), SagerDatabase::class.java)
            .allowMainThreadQueries().build()
        groups.insertDefaultIfEmpty("По умолчанию")
    }

    @After fun close() = db.close()

    private fun newGroup(name: String = "Provider", link: String = url): Long {
        val group = ProxyGroup(name = name, url = link)
        GroupRepo.insertGroup(db, group)
        return group.id
    }

    private fun populate(id: Long) {
        db.proxyDao().insert(listOf(ProxyEntity(groupId = id, type = "socks", name = "Sample")))
    }

    @Test fun repeatedLinksAreSeparateAndOnlyFirstSuccessRemovesDefault() {
        val first = newGroup()
        assertNull(GroupRepo.retireEmptyDefault(db, first, url))
        assertEquals(listOf(1L, first), groups.allIds())
        populate(first)
        assertEquals(1L, GroupRepo.retireEmptyDefault(db, first, url))
        val second = newGroup()
        populate(second)
        assertNotEquals(first, second)
        assertNull(GroupRepo.retireEmptyDefault(db, second, url))
        assertEquals(listOf(first, second), groups.allIds())
        assertEquals(1L, db.proxyDao().countByGroup(first))
        assertEquals(1L, db.proxyDao().countByGroup(second))
    }

    @Test fun attemptingToSeedAnExistingGroupDoesNotMarkIt() {
        val manual = newGroup("Default", "")
        groups.deleteById(1L)
        assertEquals(-1L, groups.insertDefaultIfEmpty("Default"))
        val id = newGroup()
        populate(id)
        assertNull(GroupRepo.retireEmptyDefault(db, id, url))
        assertEquals(listOf(manual, id), groups.allIds())
    }

    @Test fun resetAfterLastGroupWasDeletedKeepsOnlyTheSubscription() {
        val replacement = ProxyGroup(name = "Default")
        GroupRepo.insertGroup(db, replacement, placeholder = true)
        groups.deleteById(1L)
        val id = newGroup()
        populate(id)
        assertEquals(replacement.id, GroupRepo.retireEmptyDefault(db, id, url))
        assertEquals(listOf(id), groups.allIds())
    }

    @Test fun keepNonemptyDefaultAndItsProfiles() {
        val id = newGroup()
        populate(id)
        populate(1L)
        assertNull(GroupRepo.retireEmptyDefault(db, id, url))
        assertEquals(1L, db.proxyDao().countByGroup(1L))
    }

    @Test fun keepManuallyCreatedNamesake() {
        val manual = newGroup("По умолчанию", "")
        val id = newGroup()
        populate(id)
        assertEquals(1L, GroupRepo.retireEmptyDefault(db, id, url))
        assertEquals(listOf(manual, id), groups.allIds())
    }

    @Test fun protectRenamedCustomizedAndRouteOwningGroups() {
        val id = newGroup()
        populate(id)
        val original = groups.getById(1L)!!
        for (group in listOf(original.copy(name = "My servers"), original.copy(archive = true),
            original.copy(url = url), original.copy(routeId = 8), original.copy(skipAutoUpdate = true))) {
            groups.update(group)
            assertNull(GroupRepo.retireEmptyDefault(db, id, url))
            assertEquals(group, groups.getById(1L))
        }
        groups.update(original)
        db.routeDao().insertProfile(RouteProfileEntity(sourceGid = 1L))
        assertNull(GroupRepo.retireEmptyDefault(db, id, url))
    }

    @Test fun ignoreInvalidTargetOrUrlChangedWhileDownloading() {
        val id = newGroup()
        populate(id)
        assertNull(GroupRepo.retireEmptyDefault(db, id, "$url/changed"))
        assertNull(GroupRepo.retireEmptyDefault(db, 999L, url))
        groups.deleteById(id)
        assertEquals(listOf(1L), groups.allIds())
    }
}
