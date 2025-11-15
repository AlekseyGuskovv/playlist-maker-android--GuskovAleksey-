interface NetworkClient {
    fun doRequest(dto: Any): BaseResponse
}