package me.nya_n.notificationnotifier.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Entity(tableName = "targets")
@Serializable
data class InstalledApp(
    val label: String,

    @PrimaryKey
    @ColumnInfo(name = "package_name")
    @SerializedName("package_name")
    val packageName: String
)