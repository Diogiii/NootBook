package eus.julen.nootbook.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import eus.julen.nootbook.data.local.Converters
import eus.julen.nootbook.data.local.dao.LecturaDao
import eus.julen.nootbook.data.local.dao.LibroDao
import eus.julen.nootbook.data.local.dao.NotaDao
import eus.julen.nootbook.data.local.dao.SesionDao
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.Nota
import eus.julen.nootbook.data.local.entity.Sesion
import eus.julen.nootbook.data.repository.LecturaRepository
import eus.julen.nootbook.data.repository.LibroRepository
import eus.julen.nootbook.data.repository.NotaRepository
import eus.julen.nootbook.data.repository.SesionRepository

@Database(
    entities = [Libro::class, Lectura::class, Sesion::class, Nota::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NootBookDatabase : RoomDatabase() {

    abstract fun libroDao(): LibroDao
    abstract fun lecturaDao(): LecturaDao
    abstract fun sesionDao(): SesionDao
    abstract fun notaDao(): NotaDao

    companion object {
        @Volatile
        private var INSTANCE: NootBookDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE libros ADD COLUMN lecturasCount INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Crear tabla lecturas
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `lecturas` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `libroId` INTEGER NOT NULL,
                        `estado` TEXT NOT NULL,
                        `tipoProgreso` TEXT NOT NULL,
                        `paginaActual` INTEGER,
                        `capituloActual` INTEGER,
                        `fechaInicio` INTEGER,
                        `fechaFin` INTEGER,
                        `ultimaLectura` INTEGER,
                        FOREIGN KEY(`libroId`) REFERENCES `libros`(`id`) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lecturas_libroId` ON `lecturas` (`libroId`)")

                // 2. Poblar tabla lecturas desde libros
                db.execSQL(
                    """
                    INSERT INTO `lecturas` (`libroId`, `estado`, `tipoProgreso`, `paginaActual`, `capituloActual`, `fechaInicio`, `fechaFin`, `ultimaLectura`)
                    SELECT
                        `id` AS `libroId`,
                        CASE
                            WHEN `estado` = 'PENDIENTE' THEN 'TO_READ'
                            WHEN `estado` = 'LEYENDO' THEN 'READING'
                            WHEN `estado` = 'PAUSA' THEN 'PAUSED'
                            WHEN `estado` = 'TERMINADO' THEN 'FINISHED'
                            WHEN `estado` = 'ABANDONADO' THEN 'DROPPED'
                            ELSE 'TO_READ'
                        END AS `estado`,
                        CASE
                            WHEN `tipoProgreso` = 'CAPITULOS' THEN 'CHAPTERS'
                            ELSE 'PAGES'
                        END AS `tipoProgreso`,
                        `paginaActual`,
                        `capituloActual`,
                        `fechaInicio`,
                        `fechaFin`,
                        `ultimaLectura`
                    FROM `libros`
                    """.trimIndent()
                )

                // 3. Crear tabla sesiones
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sesiones` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `lecturaId` INTEGER NOT NULL,
                        `fecha` INTEGER NOT NULL,
                        `paginaInicial` INTEGER,
                        `paginaFinal` INTEGER,
                        `capituloInicial` INTEGER,
                        `capituloFinal` INTEGER,
                        `duracionMinutos` INTEGER,
                        FOREIGN KEY(`lecturaId`) REFERENCES `lecturas`(`id`) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_sesiones_lecturaId` ON `sesiones` (`lecturaId`)")

                // 4. Actualizar tabla notas con lecturaId y sesionId
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `notas_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `libroId` INTEGER NOT NULL,
                        `lecturaId` INTEGER,
                        `sesionId` INTEGER,
                        `contenido` TEXT NOT NULL,
                        `tipo` TEXT,
                        `capitulo` INTEGER,
                        `pagina` INTEGER,
                        `lecturasCount` INTEGER NOT NULL DEFAULT 0,
                        `favorito` INTEGER NOT NULL DEFAULT 0,
                        `creadoEn` INTEGER NOT NULL,
                        FOREIGN KEY(`libroId`) REFERENCES `libros`(`id`) ON DELETE CASCADE,
                        FOREIGN KEY(`lecturaId`) REFERENCES `lecturas`(`id`) ON DELETE SET NULL,
                        FOREIGN KEY(`sesionId`) REFERENCES `sesiones`(`id`) ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `notas_new` (`id`, `libroId`, `lecturaId`, `sesionId`, `contenido`, `tipo`, `capitulo`, `pagina`, `lecturasCount`, `favorito`, `creadoEn`)
                    SELECT `id`, `libroId`, NULL, NULL, `contenido`, `tipo`, `capitulo`, `pagina`, `lecturasCount`, `favorito`, `creadoEn` FROM `notas`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `notas`")
                db.execSQL("ALTER TABLE `notas_new` RENAME TO `notas`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_notas_libroId` ON `notas` (`libroId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_notas_lecturaId` ON `notas` (`lecturaId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_notas_sesionId` ON `notas` (`sesionId`)")

                // 5. Recrear tabla libros preservando paginas en totalPaginas
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `libros_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `titulo` TEXT NOT NULL,
                        `autor` TEXT,
                        `genero` TEXT,
                        `idioma` TEXT,
                        `isbn` TEXT,
                        `editorial` TEXT,
                        `anoPublicacion` INTEGER,
                        `totalPaginas` INTEGER,
                        `totalCapitulos` INTEGER,
                        `sinopsis` TEXT,
                        `portadaUri` TEXT,
                        `valoracion` INTEGER,
                        `resena` TEXT,
                        `favorito` INTEGER NOT NULL DEFAULT 0,
                        `creadoEn` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `libros_new` (`id`, `titulo`, `autor`, `genero`, `idioma`, `isbn`, `editorial`, `anoPublicacion`, `totalPaginas`, `totalCapitulos`, `sinopsis`, `portadaUri`, `valoracion`, `resena`, `favorito`, `creadoEn`)
                    SELECT `id`, `titulo`, `autor`, `genero`, `idioma`, NULL, NULL, NULL, COALESCE(`totalPaginas`, `paginas`), `totalCapitulos`, `sinopsis`, `portadaUri`, `valoracion`, `resena`, `favorito`, `creadoEn` FROM `libros`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `libros`")
                db.execSQL("ALTER TABLE `libros_new` RENAME TO `libros`")
            }
        }

        fun getDatabase(context: Context): NootBookDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NootBookDatabase::class.java,
                    "nootbook_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()

                INSTANCE = instance
                instance
            }
        }

        fun getLibroRepository(context: Context): LibroRepository {
            val database = getDatabase(context)
            return LibroRepository(database.libroDao())
        }

        fun getLecturaRepository(context: Context): LecturaRepository {
            val database = getDatabase(context)
            return LecturaRepository(database.lecturaDao())
        }

        fun getSesionRepository(context: Context): SesionRepository {
            val database = getDatabase(context)
            return SesionRepository(database.sesionDao())
        }

        fun getNotaRepository(context: Context): NotaRepository {
            val database = getDatabase(context)
            return NotaRepository(database.notaDao())
        }
    }
}
