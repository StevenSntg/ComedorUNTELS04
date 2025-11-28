package pe.edu.untels.comedoruntels04.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import pe.edu.untels.comedoruntels04.database.dao.MenuDao
import pe.edu.untels.comedoruntels04.database.dao.ReservationDao
import pe.edu.untels.comedoruntels04.database.dao.StudentDao
import pe.edu.untels.comedoruntels04.database.entities.MenuEntity
import pe.edu.untels.comedoruntels04.database.entities.ReservationEntity
import pe.edu.untels.comedoruntels04.database.entities.StudentEntity

@Database(
    entities = [
        StudentEntity::class,
        MenuEntity::class,
        ReservationEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ComedorDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao
    abstract fun menuDao(): MenuDao
    abstract fun reservationDao(): ReservationDao

    companion object {
        @Volatile
        private var INSTANCE: ComedorDatabase? = null

        fun getDatabase(context: Context): ComedorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ComedorDatabase::class.java,
                    "comedor_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
