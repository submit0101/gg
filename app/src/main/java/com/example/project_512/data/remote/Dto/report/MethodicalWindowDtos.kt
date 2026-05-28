import com.google.gson.annotations.SerializedName

data class MethodicalWindowReportDto(
    @SerializedName("rows") val rows: List<MethodicalWindowRowDto>?
)

data class MethodicalWindowRowDto(
    @SerializedName("dayName") val dayName: String?,
    @SerializedName("timeDisplay") val timeDisplay: String?,
    @SerializedName("freeTeachersCount") val freeTeachersCount: Int?,
    @SerializedName("freeTeachersNames") val freeTeachersNames: String?
)