package com.codurance.training.tasks.domain;

import java.time.LocalDate;

/** Dice al dominio qué día es, para poder controlar el tiempo en las pruebas. */
public interface Clock {
    LocalDate today();
}
