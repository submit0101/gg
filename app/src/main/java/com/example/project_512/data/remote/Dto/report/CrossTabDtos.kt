import com.google.gson.annotations.SerializedName

data class DynamicReportFilterDto(
    @SerializedName("rowField") val rowField: String,
    @SerializedName("columnField") val columnField: String,
    @SerializedName("weekTypeId") val weekTypeId: Int? = null
)

// DTO ответа Кросс-таба
data class DynamicReportResultDto(
    @SerializedName("columns") val columns: List<String>?,
    @SerializedName("rows") val rows: List<ReportRowDto>?
)

data class ReportRowDto(
    @SerializedName("rowName") val rowName: String?,
    @SerializedName("values") val values: Map<String, String>?,
    @SerializedName("totalHours") val totalHours: Double?
)