package entities;

public enum TypeEnum {
    SERIE("Série"), FILM("film"), LIVRE("Livre"), SPECTACLE("Spectacle");

    private String label;

    TypeEnum(String label) {
        this.label = label;
    }

    public String getLabel(){
        return label;
    }

}
