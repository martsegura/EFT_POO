package cl.duoc.tcgvault.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IndicadoresCartaTest {

    private static final LocalDate FECHA = LocalDate.of(2025, 6, 1);

    private final Coleccionista camila = new Coleccionista(1, "12.345.678-9", "Camila Rojas",
            "912345678", "camila.rojas@correo.cl");
    private final Coleccionista matias = new Coleccionista(2, "9.876.543-2", "Matías Herrera",
            "923456789", "matias.herrera@correo.cl");
    private final Coleccionista fernanda = new Coleccionista(3, "15.432.109-8", "Fernanda Soto",
            "934567890", "fernanda.soto@correo.cl");

    @Test
    void calculaLosIndicadoresDeLosDatosIniciales() {
        List<Carta> cartas = datosIniciales();

        assertEquals(6, IndicadoresCarta.contar(cartas));
        assertEquals(168_350L, IndicadoresCarta.sumarPrecioCalculado(cartas));
    }

    @Test
    void actualizaLosIndicadoresAlAgregarUnaCarta() {
        List<Carta> cartas = datosIniciales();
        Carta nueva = new CartaMagic("MTG-0003", "Marea de Cristal", Rareza.RARA,
                Condicion.EXCELENTE, 20_000, FECHA, EstadoCarta.RECIBIDA, fernanda,
                CartaMagic.ColorMagic.AZUL, CartaMagic.TipoMagic.INSTANTANEO);

        cartas.add(nueva);

        assertEquals(7, IndicadoresCarta.contar(cartas));
        assertEquals(168_350L + 26_000L, IndicadoresCarta.sumarPrecioCalculado(cartas));
    }

    @Test
    void actualizaLosIndicadoresAlEditarUnaCarta() {
        List<Carta> cartas = datosIniciales();
        Carta editada = cartas.get(5);
        editada.setPrecioBase(8_000);

        assertEquals(6, IndicadoresCarta.contar(cartas));
        assertEquals(168_350L + 5_000L, IndicadoresCarta.sumarPrecioCalculado(cartas));
    }

    @Test
    void actualizaLosIndicadoresAlEliminarUnaCarta() {
        List<Carta> cartas = datosIniciales();
        cartas.remove(5);

        assertEquals(5, IndicadoresCarta.contar(cartas));
        assertEquals(168_350L - 5_000L, IndicadoresCarta.sumarPrecioCalculado(cartas));
    }

    @Test
    void listaVaciaDejaIndicadoresEnCero() {
        List<Carta> cartas = new ArrayList<>();

        assertEquals(0, IndicadoresCarta.contar(cartas));
        assertEquals(0L, IndicadoresCarta.sumarPrecioCalculado(cartas));
    }

    private List<Carta> datosIniciales() {
        List<Carta> cartas = new ArrayList<>();
        cartas.add(new CartaPokemon("PKM-0001", "Dragón de Ceniza", Rareza.ULTRA_RARA,
                Condicion.NEAR_MINT, 45_000, FECHA, EstadoCarta.RECIBIDA, camila,
                CartaPokemon.TipoPokemon.DRAGON, CartaPokemon.EtapaPokemon.EVOLUCION));
        cartas.add(new CartaPokemon("PKM-0002", "Semilla Solar", Rareza.RARA,
                Condicion.EXCELENTE, 12_000, FECHA, EstadoCarta.EN_VITRINA, camila,
                CartaPokemon.TipoPokemon.PLANTA, CartaPokemon.EtapaPokemon.BASICA));
        cartas.add(new CartaMagic("MTG-0001", "Guardián del Alba", Rareza.RARA,
                Condicion.NEAR_MINT, 30_000, FECHA, EstadoCarta.EN_VITRINA, camila,
                CartaMagic.ColorMagic.BLANCO, CartaMagic.TipoMagic.CRIATURA));
        cartas.add(new CartaMagic("MTG-0002", "Ritual de Sombras", Rareza.POCO_COMUN,
                Condicion.BUENA, 8_000, FECHA, EstadoCarta.RECIBIDA, matias,
                CartaMagic.ColorMagic.NEGRO, CartaMagic.TipoMagic.CONJURO));
        cartas.add(new CartaMitos("MYL-0001", "Wyrm de la Cordillera", Rareza.ULTRA_RARA,
                Condicion.EXCELENTE, 22_000, FECHA, EstadoCarta.RECIBIDA, matias,
                CartaMitos.RazaMitos.DRAGON, CartaMitos.TipoMitos.ALIADO));
        cartas.add(new CartaMitos("MYL-0002", "Tótem del Valle", Rareza.COMUN,
                Condicion.BUENA, 4_000, FECHA, EstadoCarta.VENDIDA, fernanda,
                CartaMitos.RazaMitos.HUMANO, CartaMitos.TipoMitos.TOTEM));
        return cartas;
    }
}
