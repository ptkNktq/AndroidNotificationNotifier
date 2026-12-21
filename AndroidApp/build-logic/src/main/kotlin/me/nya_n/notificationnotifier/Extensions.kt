package me.nya_n.notificationnotifier

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val Project.libs
    get(): VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

fun VersionCatalog.version(alias: String): String {
    return findVersion(alias).get().toString()
}

fun VersionCatalog.versionOrNull(alias: String): String {
    return findVersion(alias).get().toString()
}
