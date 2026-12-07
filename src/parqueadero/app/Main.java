package parqueadero.app;

import java.time.LocalDateTime;
import java.util.List;

import parqueadero.modelo.Cliente;
import parqueadero.modelo.PlanEstudiante;
import parqueadero.modelo.PlanMensualidad;
import parqueadero.modelo.PlanNormal;
import parqueadero.modelo.TipoBicicleta;
import parqueadero.modelo.TipoCamioneta;
import parqueadero.modelo.TipoCarro;
import parqueadero.modelo.TipoMoto;
import parqueadero.modelo.TipoVehiculo;
import parqueadero.modelo.Vehiculo;
import parqueadero.pago.Daviplata;
import parqueadero.pago.Efectivo;
import parqueadero.pago.MedioPago;
import parqueadero.pago.Nequi;
import parqueadero.pago.Tarjeta;
import parqueadero.notificacion.NotificadorCorreo;
import parqueadero.presentacion.ImpresoraReportesConsola;
import parqueadero.presentacion.ImpresoraTiquetesConsola;
import parqueadero.repositorio.RepositorioMemoria;
import parqueadero.roles.Administrador;
import parqueadero.roles.Taquillero;
import parqueadero.servicio.Caja;
import parqueadero.servicio.Notificador;
import parqueadero.servicio.RepositorioRegistros;
import parqueadero.servicio.ServicioAdministracion;
import parqueadero.servicio.ServicioTaquilla;
import parqueadero.servicio.Tarifario;

public class Main {

    public static void main(String[] args) {
        // CAMBIO (OCP): aquí se decide qué tipos de vehículo y qué medios de pago existen.
        // Las decisiones no desaparecen: se concentran en un solo lugar, el punto de armado.
        TipoVehiculo carro = new TipoCarro();
        TipoVehiculo moto = new TipoMoto();
        TipoVehiculo bicicleta = new TipoBicicleta();
        // PARTE 3: nuevo tipo de vehículo solicitado por el parqueadero (solo se registra aquí).
        TipoVehiculo camioneta = new TipoCamioneta();
        MedioPago efectivo = new Efectivo();
        MedioPago tarjeta = new Tarjeta();
        MedioPago nequi = new Nequi();
        // PARTE 3: nuevo medio de pago solicitado por el parqueadero (solo se registra aquí).
        MedioPago daviplata = new Daviplata();

        // CAMBIO (DIP, guía 9): Main es el ÚNICO punto de ensamblaje. Es el único lugar que conoce
        // las clases concretas (RepositorioMemoria, NotificadorCorreo, las impresoras de consola)
        // y se las entrega a los servicios por constructor. Se crean una sola vez y se comparten.
        RepositorioRegistros repositorio = new RepositorioMemoria();
        Notificador notificador = new NotificadorCorreo();
        Caja caja = new Caja(List.of(efectivo, tarjeta, nequi, daviplata));

        ServicioTaquilla servicioTaquilla = new ServicioTaquilla(repositorio, notificador, new Tarifario(), caja,
                new ImpresoraTiquetesConsola());
        ServicioAdministracion servicioAdministracion = new ServicioAdministracion(repositorio, notificador, caja,
                new ImpresoraReportesConsola(List.of(carro, moto, bicicleta, camioneta)));

        Taquillero taquillero = new Taquillero("Pedro", servicioTaquilla);
        Administrador administrador = new Administrador("Laura", servicioAdministracion);

        Cliente ana = new Cliente("Ana Gomez", "ana@correo.com", new PlanNormal());
        Cliente luis = new Cliente("Luis Rios", null, new PlanEstudiante());
        Cliente marta = new Cliente("Marta Lopez", "marta@correo.com", new PlanMensualidad());
        Cliente jorge = new Cliente("Jorge Perez", null, new PlanNormal());

        taquillero.registrarEntrada(new Vehiculo("ABC123", carro), ana, LocalDateTime.of(2026, 11, 27, 8, 0));
        taquillero.registrarEntrada(new Vehiculo("XYZ98F", moto), luis, LocalDateTime.of(2026, 11, 27, 8, 15));
        taquillero.registrarEntrada(new Vehiculo("B-07", bicicleta), luis, LocalDateTime.of(2026, 11, 27, 8, 30));
        taquillero.registrarEntrada(new Vehiculo("DEF456", carro), marta, LocalDateTime.of(2026, 11, 27, 9, 0));
        taquillero.registrarEntrada(new Vehiculo("GHI789", carro), jorge, LocalDateTime.of(2026, 11, 27, 9, 10));

        taquillero.registrarSalida("ABC123", LocalDateTime.of(2026, 11, 27, 10, 20), efectivo);
        taquillero.registrarSalida("XYZ98F", LocalDateTime.of(2026, 11, 27, 9, 0), nequi);
        taquillero.registrarSalida("B-07", LocalDateTime.of(2026, 11, 27, 12, 0), tarjeta);
        taquillero.registrarSalida("DEF456", LocalDateTime.of(2026, 11, 27, 17, 0), efectivo);
        taquillero.registrarSalida("ZZZ000", LocalDateTime.of(2026, 11, 27, 17, 5), efectivo);

        // PARTE 3: la camioneta de Jorge Perez entra a las 13:00 y sale a las 15:30 pagando con Daviplata.
        taquillero.registrarEntrada(new Vehiculo("JKL321", camioneta), jorge, LocalDateTime.of(2026, 11, 27, 13, 0));
        taquillero.registrarSalida("JKL321", LocalDateTime.of(2026, 11, 27, 15, 30), daviplata);

        administrador.cerrarCaja();
        administrador.generarReporteMensual();
        administrador.enviarCorreoPromocional("Este fin de semana la primera hora es gratis.");
    }
}
