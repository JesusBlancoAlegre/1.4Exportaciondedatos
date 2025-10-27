package Nivel1;

import java.util.ArrayList;

public class MainEstudiantes {
    public static void main(String[] args) {
        ArrayList<Estudiante> lista = new ArrayList<>();
        lista.add(new Estudiante(1, "Juan", "García López", 20, 8.5));
        lista.add(new Estudiante(2, "María", "Rodríguez", 19, 9.2));
        lista.add(new Estudiante(3, "Pedro", "Martínez", 21, 7.8));
        lista.add(new Estudiante(4, "Ana", "López", 20, 8.9));
        lista.add(new Estudiante(5, "Carlos", "Sánchez", 22, 6.5));

        ExportadorEstudiantes.exportarCSV(lista, "estudiantes.csv");
        ExportadorEstudiantes.exportarXML(lista, "estudiantes.xml");
        ExportadorEstudiantes.exportarJSON(lista, "estudiantes.json");
    }
}
