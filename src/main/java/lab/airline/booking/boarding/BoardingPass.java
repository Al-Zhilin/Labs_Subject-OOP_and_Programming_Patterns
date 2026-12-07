package lab.airline.booking.boarding;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Посадочный талон. Создание дорогое: талон владеет большим буфером печати.
 * Талон изменяемый (его заполняют и печатают заново), поэтому пригоден для пула;
 * перед повторным использованием его состояние сбрасывается методом reset().
 */
public class BoardingPass {

    /** Размер буфера печати, байт (растровое изображение талона). */
    public static final int BUFFER_SIZE = 256 * 1024;

    private final byte[] buffer = new byte[BUFFER_SIZE];
    private int usedBytes;

    private String passenger;
    private String flightNumber;
    private int seatNumber;

    public void fill(String passenger, String flightNumber, int seatNumber) {
        if (passenger == null || passenger.isBlank()) {
            throw new IllegalArgumentException("Не задан пассажир");
        }
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Не задан номер рейса");
        }
        if (seatNumber < 1) {
            throw new IllegalArgumentException("Номер места должен быть больше нуля: " + seatNumber);
        }
        this.passenger = passenger.trim();
        this.flightNumber = flightNumber.trim();
        this.seatNumber = seatNumber;
    }

    /** Напечатать талон в буфер. Возвращает число записанных байт. */
    public int print() {
        if (passenger == null) {
            throw new IllegalStateException("Талон не заполнен");
        }
        byte[] text = ("ПОСАДОЧНЫЙ ТАЛОН | " + passenger + " | рейс " + flightNumber
                + " | место " + seatNumber).getBytes(StandardCharsets.UTF_8);
        if (text.length > buffer.length) {
            throw new IllegalArgumentException("Данные посадочного талона не помещаются в буфер печати");
        }
        System.arraycopy(text, 0, buffer, 0, text.length);
        usedBytes = text.length;
        return usedBytes;
    }

    /** Напечатанный текст; до печати и после сброса - пустая строка. */
    public String printedText() {
        return new String(buffer, 0, usedBytes, StandardCharsets.UTF_8);
    }

    /** Привести талон в исходное состояние: данные пассажира и напечатанное стираются. */
    public void reset() {
        Arrays.fill(buffer, 0, usedBytes, (byte) 0);
        usedBytes = 0;
        passenger = null;
        flightNumber = null;
        seatNumber = 0;
    }

    public String getPassenger() {
        return passenger;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    /** Есть ли в буфере напечатанные данные. Нужен тесту очистки: после сброса буфер обязан быть нулевым. */
    boolean isBufferClean() {
        for (int i = 0; i < buffer.length; i++) {
            if (buffer[i] != 0) {
                return false;
            }
        }
        return true;
    }
}
