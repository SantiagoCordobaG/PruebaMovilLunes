package Data
import androidx.room.Entity
import androidx.room.PrimaryKey



@Entity(tableName = "producto")
data class Producto(@PrimaryKey(autoGenerate = true) val id: Int = 0,
                    val proId: String,
                    val proDesc: String,
                    val proPrecio: Double,
                    val proEstado: String)
