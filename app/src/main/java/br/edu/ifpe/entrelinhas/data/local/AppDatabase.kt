package br.edu.ifpe.entrelinhas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import br.edu.ifpe.entrelinhas.data.local.dao.ClienteDao
import br.edu.ifpe.entrelinhas.data.local.dao.CompraMaterialDao
import br.edu.ifpe.entrelinhas.data.local.dao.ItemPedidoDao
import br.edu.ifpe.entrelinhas.data.local.dao.MaterialDao
import br.edu.ifpe.entrelinhas.data.local.dao.PedidoDao
import br.edu.ifpe.entrelinhas.data.local.dao.ProdutoDao
import br.edu.ifpe.entrelinhas.data.local.dao.TipoMaterialDao
import br.edu.ifpe.entrelinhas.data.local.dao.CategoriaDao
import br.edu.ifpe.entrelinhas.data.local.entity.Cliente
import br.edu.ifpe.entrelinhas.data.local.entity.CompraMaterial
import br.edu.ifpe.entrelinhas.data.local.entity.ItemPedido
import br.edu.ifpe.entrelinhas.data.local.entity.Material
import br.edu.ifpe.entrelinhas.data.local.entity.Pedido
import br.edu.ifpe.entrelinhas.data.local.entity.Produto
import br.edu.ifpe.entrelinhas.data.local.entity.Categoria
import br.edu.ifpe.entrelinhas.data.local.entity.TipoMaterial
import br.edu.ifpe.entrelinhas.data.local.dao.ProdutoMaterialDao
import br.edu.ifpe.entrelinhas.data.local.entity.ProdutoMaterial

@Database(
    entities = [
        TipoMaterial::class,
        Material::class,
        CompraMaterial::class,
        Cliente::class,
        Produto::class,
        Pedido::class,
        ItemPedido::class,
        Categoria::class,
        ProdutoMaterial::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun tipoMaterialDao(): TipoMaterialDao
    abstract fun materialDao(): MaterialDao
    abstract fun compraMaterialDao(): CompraMaterialDao

    abstract fun clienteDao(): ClienteDao
    abstract fun produtoDao(): ProdutoDao

    abstract fun pedidoDao(): PedidoDao
    abstract fun itemPedidoDao(): ItemPedidoDao

    abstract fun categoriaDao(): CategoriaDao

    abstract fun produtoMaterialDao(): ProdutoMaterialDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Versão 5 -> 6. Os dados que já existem continuam.
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Pedido: três colunas novas
                db.execSQL("ALTER TABLE Pedido ADD COLUMN concluidoEm INTEGER")
                db.execSQL("ALTER TABLE Pedido ADD COLUMN arquivado INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE Pedido ADD COLUMN lembrarEm INTEGER")

                // CompraMaterial: o SQLite não muda uma chave estrangeira no lugar,
                // então a tabela é refeita, com as compras copiadas.
                db.execSQL(
                    "CREATE TABLE CompraMaterial_novo (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "materialId INTEGER, " +
                        "quantidade REAL NOT NULL, " +
                        "valorPago INTEGER NOT NULL, " +
                        "data INTEGER NOT NULL, " +
                        "FOREIGN KEY(materialId) REFERENCES Material(id) " +
                        "ON UPDATE NO ACTION ON DELETE SET NULL)"
                )
                db.execSQL(
                    "INSERT INTO CompraMaterial_novo (id, materialId, quantidade, valorPago, data) " +
                        "SELECT id, materialId, quantidade, valorPago, data FROM CompraMaterial"
                )
                db.execSQL("DROP TABLE CompraMaterial")
                db.execSQL("ALTER TABLE CompraMaterial_novo RENAME TO CompraMaterial")
                db.execSQL("CREATE INDEX index_CompraMaterial_materialId ON CompraMaterial(materialId)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "entrelinhas.db"
                )
                    .addMigrations(MIGRATION_5_6)
                    // Só para a fase de desenvolvimento: ao mudar a versão, apaga e recria o banco.
                    // Antes de ter dados reais, troque por Migration.
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}