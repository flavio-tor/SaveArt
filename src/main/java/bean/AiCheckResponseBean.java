package bean;

//DTO dall'API esterna: esito dell'analisi e grado di fiducia (0.0 - 1.0)
public record AiCheckResponseBean(boolean aiGenerated, double confidence) {
}