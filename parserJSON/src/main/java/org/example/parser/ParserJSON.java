package org.example.parser;

import jakarta.json.*;
import org.example.Main;
import org.example.modelo.Direccion;
import org.example.modelo.Empleado;
import org.example.modelo.Telefono;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ParserJSON {

    JsonReader reader;
    JsonStructure structure;

    public ParserJSON() {
        try (InputStream is = new FileInputStream("src/main/resources/nuevo.json")) {
            reader = Json.createReader(is);
            structure = reader.read();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void guardarCambios() {
        try (FileWriter writer = new FileWriter("src/main/resources/nuevo.json")) {
            JsonWriter jsonWriter = Json.createWriter(writer);
            jsonWriter.write(structure);
            jsonWriter.close();
            System.out.println("Cambios guardados en src/main/resources/nuevo.json");
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error al guardar el archivo JSON");
        }
    }

    public List<Empleado> obtenerEmpleados() {
        List<Empleado> empleados = new ArrayList<>();
        JsonObject root = structure.asJsonObject();
        JsonObject datos = root.getJsonObject("datos");

        Empleado emp = new Empleado();
        emp.setId(datos.getInt("id"));
        emp.setNombre(datos.getString("firstName"));
        emp.setApellido(datos.getString("lastName"));
        emp.setEdad(datos.getInt("age"));
        emp.setDir(obtenerDir(datos.getJsonObject("address")));
        emp.setTelefonos(obtenerTelefonos(datos.getJsonArray("phoneNumbers")));
        empleados.add(emp);

        return empleados;
    }

    private Direccion obtenerDir(JsonObject direccion) {
        Direccion dire = new Direccion();
        dire.setCalle(direccion.getString("streetAddress"));
        dire.setCiudad(direccion.getString("city"));
        dire.setEstado(direccion.getString("state"));
        dire.setCp(direccion.getInt("postalCode"));
        return dire;
    }

    private List<Telefono> obtenerTelefonos(JsonArray telefonos) {
        List<Telefono> telefonoList = new ArrayList<>();
        for (JsonValue jv : telefonos) {
            JsonObject jsonTelefono = jv.asJsonObject();
            Telefono telefono = new Telefono();
            telefono.setTipo(jsonTelefono.getString("type"));
            telefono.setNumero(jsonTelefono.getString("number"));
            telefonoList.add(telefono);
        }
        return telefonoList;
    }

    public void agregarEmpleado2(Empleado empleado) {
        JsonObjectBuilder nuevo = Json.createObjectBuilder();

        JsonArrayBuilder tel = Json.createArrayBuilder();
        for (Telefono t : empleado.getTelefonos()) {
            tel.add(Json.createObjectBuilder()
                    .add("type", t.getTipo())
                    .add("number", t.getNumero())
            );
        }

        JsonObject nuevoEmpleado = nuevo
                .add("id", empleado.getId())
                .add("FirstName", empleado.getNombre())
                .add("LastName", empleado.getApellido())
                .add("Age", empleado.getEdad())
                .add("address", Json.createObjectBuilder()
                        .add("streetAddress", empleado.getDir().getCalle())
                        .add("city", empleado.getDir().getCiudad())
                        .add("state", empleado.getDir().getEstado())
                        .add("postalCode", empleado.getDir().getCp()))
                .add("phoneNumbers", tel)
                .build();

        JsonObject nuevo1 = structure.asJsonObject();
        JsonArray Datos1;
        if (nuevo1.containsKey("datos1") && nuevo1.get("datos1").getValueType() == JsonValue.ValueType.ARRAY) {
            Datos1 = nuevo1.getJsonArray("datos1");
        } else {
            Datos1 = Json.createArrayBuilder().build();
        }

        JsonArrayBuilder arrayBuilder = Json.createArrayBuilder(Datos1);
        arrayBuilder.add(nuevoEmpleado);

        structure = Json.createObjectBuilder(nuevo1)
                .add("datos1", arrayBuilder.build())
                .build();


        guardarCambios();
    }

    public void borrarEmpleadoPorId(int id) {
        JsonObject nuevo = structure.asJsonObject();
        JsonArray array = nuevo.getJsonArray("datos1");
        JsonArrayBuilder dato = Json.createArrayBuilder();
        boolean encontrado = false;

        for (JsonValue val : array) {
            JsonObject emp = val.asJsonObject();
            if (emp.getInt("id", -1) != id) {
                dato.add(emp);
            } else {
                encontrado = true;
            }
        }

        if (encontrado) {
            structure = Json.createObjectBuilder(nuevo)
                    .add("datos1", dato.build())
                    .build();
            System.out.println("Empleado con id " + id + " eliminado de datos1.");

            guardarCambios();
        } else {
            System.out.println("No se encontró un empleado con id " + id);
        }
    }

    public Empleado buscarEmpleadoPorId(int id) {
        JsonObject nuevo = structure.asJsonObject();

        JsonArray array = nuevo.getJsonArray("datos1");
        for (JsonValue val : array) {
            JsonObject emp = val.asJsonObject();
            if (emp.getInt("id", -1) == id) {
                Empleado e = new Empleado();
                e.setId(emp.getInt("id"));
                e.setNombre(emp.getString("FirstName"));
                e.setApellido(emp.getString("LastName"));
                e.setEdad(emp.getInt("Age"));
                e.setDir(obtenerDir(emp.getJsonObject("address")));
                e.setTelefonos(obtenerTelefonos(emp.getJsonArray("phoneNumbers")));
                return e;
            }
        }
        return null;
    }

    public void contenido1() {
        JsonObject nuevo = structure.asJsonObject();
        for (String clave : nuevo.keySet()) {
            System.out.println(clave + ":");
            JsonValue valor = nuevo.get(clave);

            if (valor.getValueType() == JsonValue.ValueType.OBJECT) {
                imprimirObjeto(valor.asJsonObject());
            } else if (valor.getValueType() == JsonValue.ValueType.ARRAY) {
                JsonArray array = valor.asJsonArray();
                for (JsonValue j : array) {
                    if (j.getValueType() == JsonValue.ValueType.OBJECT) {
                        imprimirObjeto(j.asJsonObject());
                    } else {
                        System.out.println(j);
                    }
                }
            } else {
                System.out.println(valor);
            }
        }
    }

    private void imprimirObjeto(JsonObject obj) {
        for (String k : obj.keySet()) {
            JsonValue v = obj.get(k);
            if (v.getValueType() == JsonValue.ValueType.OBJECT) {
                System.out.println(k + ":");
                imprimirObjeto(v.asJsonObject());
            } else if (v.getValueType() == JsonValue.ValueType.ARRAY) {
                System.out.println(k + ":");
                JsonArray arr = v.asJsonArray();
                for (JsonValue a : arr) {
                    if (a.getValueType() == JsonValue.ValueType.OBJECT) {
                        imprimirObjeto(a.asJsonObject());
                    } else {
                        System.out.println(a);
                    }
                }
            } else {
                System.out.println(k + ": " + v);
            }
        }
    }

    public static void menu() {
        ParserJSON parser = new ParserJSON();
        Scanner scanner = new Scanner(System.in);

        int op;
        do {
            System.out.println("\n Menu ");
            System.out.println("1. Agregar Empleado");
            System.out.println("2. Eliminar Empleado");
            System.out.println("3. Mostrar todos los Empleados");
            System.out.println("4. Salir");
            System.out.print("Opción: ");
            op = scanner.nextInt();
            scanner.nextLine();

            switch (op) {
                case 1:
                    Empleado emp = new Empleado();

                    System.out.print("Ingresa el id: ");
                    emp.setId(scanner.nextInt());
                    scanner.nextLine();

                    System.out.print("Ingresa el nombre del empleado: ");
                    emp.setNombre(scanner.nextLine());

                    System.out.print("Ingresa el apellido del empleado: ");
                    emp.setApellido(scanner.nextLine());

                    System.out.print("Ingresa la edad del empleado: ");
                    emp.setEdad(scanner.nextInt());
                    scanner.nextLine();

                    System.out.println(" Direccion ");
                    System.out.print("Calle: ");
                    String calle = scanner.nextLine();
                    System.out.print("Ciudad: ");
                    String ciudad = scanner.nextLine();
                    System.out.print("Estado: ");
                    String estado = scanner.nextLine();
                    System.out.print("Codigo Postal: ");
                    int cp = scanner.nextInt();
                    scanner.nextLine();

                    Direccion dir = new Direccion(calle, ciudad, estado, cp);
                    emp.setDir(dir);

                    List<Telefono> telefonos = new ArrayList<>();
                    String otroTel;
                    do {
                        System.out.print("Tipo de telefono (ej: Celular, Casa): ");
                        String tipo = scanner.nextLine();
                        System.out.print("Numero: ");
                        String numero = scanner.nextLine();
                        telefonos.add(new Telefono(tipo, numero));

                        System.out.print("Deseas agregar otro telefono? (s/n): ");
                        otroTel = scanner.nextLine();
                    } while (!otroTel.equalsIgnoreCase("n"));

                    emp.setTelefonos(telefonos);

                    parser.agregarEmpleado2(emp);
                    System.out.println("Empleado agregado con exito.");
                    break;

                case 2:
                    System.out.print("Ingresa el ID del empleado a eliminar: ");
                    int idEliminar = scanner.nextInt();
                    scanner.nextLine();

                    parser.borrarEmpleadoPorId(idEliminar);
                    System.out.println("Empleado eliminado con exito");
                    break;

                case 3:
                    System.out.println(" Lista de empleado ");
                    parser.contenido1();
                    break;

                case 4:
                    System.out.println("Saliendo...");
                    break;

                default:
                    System.out.println("Opcion inválida.");
            }

        } while (op != 4);

        scanner.close();
    }
}
