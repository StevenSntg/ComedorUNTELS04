package pe.edu.untels.comedoruntels04.database.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import pe.edu.untels.comedoruntels04.database.entities.MenuEntity

@Dao
interface MenuDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(menu: MenuEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(menus: List<MenuEntity>)

    @Update
    suspend fun update(menu: MenuEntity)

    @Delete
    suspend fun delete(menu: MenuEntity)

    @Query("SELECT * FROM menus WHERE date = :date LIMIT 1")
    suspend fun getMenuByDate(date: String): MenuEntity?

    @Query("SELECT * FROM menus WHERE date = :date LIMIT 1")
    fun getMenuByDateLive(date: String): LiveData<MenuEntity?>

    @Query("SELECT * FROM menus WHERE weekNumber = :weekNumber ORDER BY date ASC")
    suspend fun getMenusByWeek(weekNumber: Int): List<MenuEntity>

    @Query("SELECT * FROM menus WHERE weekNumber = :weekNumber ORDER BY date ASC")
    fun getMenusByWeekLive(weekNumber: Int): LiveData<List<MenuEntity>>

    @Query("SELECT * FROM menus ORDER BY date ASC")
    fun getAllMenus(): LiveData<List<MenuEntity>>

    @Query("DELETE FROM menus")
    suspend fun deleteAll()

    @Query("DELETE FROM menus WHERE weekNumber < :weekNumber")
    suspend fun deleteOldMenus(weekNumber: Int)
}
