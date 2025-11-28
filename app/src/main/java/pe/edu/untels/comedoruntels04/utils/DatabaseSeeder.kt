package pe.edu.untels.comedoruntels04.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.edu.untels.comedoruntels04.database.entities.MenuEntity
import pe.edu.untels.comedoruntels04.database.entities.StudentEntity
import pe.edu.untels.comedoruntels04.repository.ComedorRepository
import java.text.SimpleDateFormat
import java.util.*

class DatabaseSeeder(private val repository: ComedorRepository) {

    suspend fun seedDatabase() = withContext(Dispatchers.IO) {
        // Insertar estudiantes de prueba (solo si no existen)
        val existingStudent = repository.getStudent("2223110056")
        if (existingStudent == null) {
            seedStudents()
        }

        // Siempre insertar menús (se actualizan cada vez)
        seedMenus()
    }

    private suspend fun seedStudents() {
        val students = listOf(
            StudentEntity(
                studentCode = "2223110056",
                name = "Juan Pérez García",
                email = "2223110056@untels.edu.pe",
                career = "Ingeniería de Sistemas",
                password = "123456", // En producción debe estar hasheada
                totalReservations = 0,
                createdAt = System.currentTimeMillis()
            ),
            StudentEntity(
                studentCode = "2223110057",
                name = "María López Sánchez",
                email = "2223110057@untels.edu.pe",
                career = "Ingeniería Ambiental",
                password = "123456",
                totalReservations = 0,
                createdAt = System.currentTimeMillis()
            ),
            StudentEntity(
                studentCode = "2223110058",
                name = "Carlos Ramírez Torres",
                email = "2223110058@untels.edu.pe",
                career = "Administración de Empresas",
                password = "123456",
                totalReservations = 0,
                createdAt = System.currentTimeMillis()
            )
        )

        students.forEach { repository.registerStudent(it) }
    }

    private suspend fun seedMenus() {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "PE"))

        // Obtener el lunes de esta semana
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val weekNumber = calendar.get(Calendar.WEEK_OF_YEAR)

        // Eliminar menús antiguos antes de insertar nuevos
        repository.deleteOldMenus(weekNumber - 1)

        val menus = mutableListOf<MenuEntity>()

        // Lunes
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        menus.add(
            MenuEntity(
                date = dateFormat.format(calendar.time),
                dayName = dayFormat.format(calendar.time).replaceFirstChar { it.uppercase() },
                breakfast = "• Pan francés con huevo revuelto\n• Jugo de papaya natural\n• Café americano o leche\n• Mantequilla y mermelada",
                lunch = "• Sopa criolla con fideos\n• Arroz con pollo guisado al estilo norteño\n• Ensalada fresca de lechuga y tomate\n• Refresco de maracuyá\n• Fruta de postre",
                dinner = "• Sándwich triple de jamón y queso\n• Té caliente de hierbas\n• Manzana o plátano",
                weekNumber = weekNumber
            )
        )

        // Martes
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        menus.add(
            MenuEntity(
                date = dateFormat.format(calendar.time),
                dayName = dayFormat.format(calendar.time).replaceFirstChar { it.uppercase() },
                breakfast = "• Tamales peruanos caseros\n• Leche caliente con quinua\n• Pan integral con mantequilla\n• Mermelada de fresa",
                lunch = "• Crema de verduras nutritiva\n• Arroz con lomo saltado criollo\n• Ensalada de lechuga y zanahoria\n• Chicha morada tradicional\n• Gelatina de postre",
                dinner = "• Hot dog con salchichas premium\n• Emoliente tradicional\n• Naranja o mandarina",
                weekNumber = weekNumber
            )
        )

        // Miércoles
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        menus.add(
            MenuEntity(
                date = dateFormat.format(calendar.time),
                dayName = dayFormat.format(calendar.time).replaceFirstChar { it.uppercase() },
                breakfast = "• Pan con palta y tomate\n• Jugo de naranja recién exprimido\n• Café con leche\n• Huevo sancochado",
                lunch = "• Chupe de pescado a la limeña\n• Arroz con pescado frito y salsa criolla\n• Ensalada de pepino y tomate\n• Refresco de piña\n• Mazamorra morada",
                dinner = "• Sándwich de pollo deshilachado\n• Té de manzanilla\n• Plátano de seda",
                weekNumber = weekNumber
            )
        )

        // Jueves
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        menus.add(
            MenuEntity(
                date = dateFormat.format(calendar.time),
                dayName = dayFormat.format(calendar.time).replaceFirstChar { it.uppercase() },
                breakfast = "• Avena caliente con frutas frescas\n• Pan integral con mantequilla\n• Café americano\n• Queso fresco",
                lunch = "• Sopa de lentejas nutritiva\n• Tallarines rojos con carne molida\n• Ensalada mixta variada\n• Refresco de maracuyá\n• Arroz con leche",
                dinner = "• Pan con tortilla de huevo y verduras\n• Té de anís\n• Mandarina o pera",
                weekNumber = weekNumber
            )
        )

        // Viernes
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        menus.add(
            MenuEntity(
                date = dateFormat.format(calendar.time),
                dayName = dayFormat.format(calendar.time).replaceFirstChar { it.uppercase() },
                breakfast = "• Pan con huevo frito y tocino\n• Jugo de piña natural\n• Leche con avena\n• Queso y mermelada",
                lunch = "• Caldo de gallina criollo\n• Arroz con frijoles y pollo broaster\n• Ensalada criolla tradicional\n• Chicha morada heladita\n• Suspiro limeño de postre",
                dinner = "• Empanada de carne jugosa\n• Té de manzanilla con miel\n• Fruta variada de estación",
                weekNumber = weekNumber
            )
        )

        repository.insertMenus(menus)
    }
}
