package bean;

//DTO verso l'API esterna: trasporta solo il dato da analizzare, nessuna logica
public record AiCheckRequestBean(String filePath) {
}