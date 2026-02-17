package com.ollainteligente.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ollainteligente.data.dao.*
import com.ollainteligente.data.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Olla::class, Receta::class, MenuSemanal::class, Tip::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ollaDao(): OllaDao
    abstract fun recetaDao(): RecetaDao
    abstract fun menuSemanalDao(): MenuSemanalDao
    abstract fun tipDao(): TipDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "olla_inteligente_db"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(database: AppDatabase) {
            val recetaDao = database.recetaDao()
            val tipDao = database.tipDao()

            // 20 Recetas variadas con cantidades específicas
            val recetas = listOf(
                // SEGUNDOS
                Receta(
                    0,
                    "Arroz con Pollo",
                    2.5,
                    450,
                    "arroz:0.15,pollo:0.20,arveja:0.05,zanahoria:0.08,ajo:0.01,aceite:0.02",
                    "segundo"
                ),
                Receta(
                    0,
                    "Tallarín Saltado",
                    2.0,
                    400,
                    "tallarín:0.15,carne:0.15,cebolla:0.08,tomate:0.08,sillao:0.02,aceite:0.03",
                    "segundo"
                ),
                Receta(
                    0,
                    "Arroz Chaufa",
                    1.8,
                    380,
                    "arroz:0.15,huevo:0.08,cebolla china:0.04,sillao:0.02,aceite:0.03,pollo:0.10",
                    "segundo"
                ),
                Receta(
                    0,
                    "Guiso de Carne",
                    2.2,
                    420,
                    "carne:0.18,papa:0.15,zanahoria:0.08,arveja:0.06,cebolla:0.05,tomate:0.06,aceite:0.02",
                    "segundo"
                ),
                Receta(
                    0,
                    "Seco de Pollo",
                    2.3,
                    410,
                    "pollo:0.20,papa:0.15,arveja:0.06,zanahoria:0.08,cilantro:0.02,ajo:0.01,aceite:0.02",
                    "segundo"
                ),
                Receta(
                    0,
                    "Ají de Gallina",
                    2.8,
                    460,
                    "pollo:0.20,pan:0.05,leche:0.10,ají amarillo:0.03,papa:0.15,huevo:0.05,aceite:0.02",
                    "segundo"
                ),
                Receta(
                    0,
                    "Estofado de Pollo",
                    2.1,
                    390,
                    "pollo:0.20,papa:0.12,zanahoria:0.08,arveja:0.05,tomate:0.06,cebolla:0.05,aceite:0.02",
                    "segundo"
                ),
                Receta(
                    0,
                    "Arroz con Atún",
                    1.6,
                    350,
                    "arroz:0.15,atún:0.08,cebolla:0.05,tomate:0.05,ajo:0.01,aceite:0.02",
                    "segundo"
                ),

                // SOPAS
                Receta(
                    0,
                    "Sopa de Verduras",
                    0.8,
                    180,
                    "papa:0.15,zanahoria:0.08,apio:0.05,zapallo:0.10,cebolla:0.03",
                    "sopa"
                ),
                Receta(
                    0,
                    "Caldo de Pollo",
                    1.5,
                    250,
                    "pollo:0.15,papa:0.10,zanahoria:0.06,apio:0.04,cebolla:0.03,fideos:0.05",
                    "sopa"
                ),
                Receta(
                    0,
                    "Sopa de Quinua",
                    1.2,
                    220,
                    "quinua:0.08,papa:0.12,zanahoria:0.06,arveja:0.04,cebolla:0.03,huevo:0.05",
                    "sopa"
                ),
                Receta(
                    0,
                    "Crema de Zapallo",
                    1.0,
                    200,
                    "zapallo:0.20,papa:0.10,cebolla:0.04,leche:0.08,queso:0.03",
                    "sopa"
                ),

                // VEGETARIANOS
                Receta(
                    0,
                    "Lentejas Guisadas",
                    1.2,
                    320,
                    "lentejas:0.12,cebolla:0.06,zanahoria:0.08,tomate:0.05,aceite:0.02",
                    "vegetariano"
                ),
                Receta(
                    0,
                    "Arroz con Menestras",
                    1.3,
                    340,
                    "arroz:0.12,frijol:0.10,cebolla:0.05,ajo:0.01,aceite:0.02",
                    "vegetariano"
                ),
                Receta(
                    0,
                    "Tortilla de Verduras",
                    1.1,
                    260,
                    "huevo:0.10,papa:0.08,cebolla:0.05,tomate:0.05,arveja:0.04,aceite:0.02",
                    "vegetariano"
                ),
                Receta(
                    0,
                    "Quinotto de Verduras",
                    1.4,
                    310,
                    "quinua:0.10,zapallo:0.08,zanahoria:0.06,arveja:0.05,cebolla:0.04,queso:0.03",
                    "vegetariano"
                ),

                // ENTRADAS
                Receta(
                    0,
                    "Causa Rellena",
                    1.5,
                    280,
                    "papa:0.20,atún:0.08,mayonesa:0.03,limón:0.02,ají:0.01,huevo:0.05",
                    "entrada"
                ),
                Receta(
                    0,
                    "Ensalada Rusa",
                    1.2,
                    240,
                    "papa:0.15,zanahoria:0.08,arveja:0.06,mayonesa:0.04,huevo:0.05,betarraga:0.05",
                    "entrada"
                ),
                Receta(
                    0,
                    "Papa a la Huancaína",
                    1.3,
                    290,
                    "papa:0.20,queso:0.05,ají amarillo:0.03,leche:0.05,galleta:0.02,huevo:0.05",
                    "entrada"
                ),
                Receta(
                    0,
                    "Ensalada Verde",
                    0.9,
                    150,
                    "lechuga:0.10,tomate:0.08,pepino:0.06,cebolla:0.03,limón:0.02,aceite:0.02",
                    "entrada"
                )
            )
            recetas.forEach { recetaDao.insertReceta(it) }

            // Tips ampliados
            val tips = listOf(
                Tip(
                    0,
                    "Verduras de Temporada",
                    "Compra verduras de temporada, son más baratas y frescas. Consulta el calendario de cosechas.",
                    "presupuesto"
                ),
                Tip(
                    0,
                    "Almacenamiento Correcto",
                    "Guarda las verduras en bolsas perforadas en el refrigerador para que duren más.",
                    "conservacion"
                ),
                Tip(
                    0,
                    "Proteína Económica",
                    "Las menestras (lentejas, frijoles) son excelente fuente de proteína económica y saludable.",
                    "nutricion"
                ),
                Tip(
                    0,
                    "Planifica tu Compra",
                    "Haz una lista antes de ir al mercado para evitar gastos innecesarios y compras impulsivas.",
                    "presupuesto"
                ),
                Tip(
                    0,
                    "Congela Porciones",
                    "Congela las sobras en porciones individuales para tener comida lista cuando la necesites.",
                    "conservacion"
                ),
                Tip(
                    0,
                    "Combina Proteínas",
                    "Mezcla arroz con menestras para obtener proteína completa de calidad.",
                    "nutricion"
                ),
                Tip(
                    0,
                    "Compra al Por Mayor",
                    "Los productos secos como arroz y fideos son más baratos al comprarlos en cantidad.",
                    "presupuesto"
                ),
                Tip(
                    0,
                    "Hierbas Frescas",
                    "Cultiva tus propias hierbas aromáticas en casa, es económico y siempre tendrás frescas.",
                    "presupuesto"
                )
            )
            tips.forEach { tipDao.insertTips(listOf(it)) }
        }
    }
}