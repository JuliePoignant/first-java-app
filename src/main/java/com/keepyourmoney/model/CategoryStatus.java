package com.keepyourmoney.model;

import java.math.BigDecimal;

public record CategoryStatus (String category, int percentage, BigDecimal budget, BigDecimal spent, BigDecimal remaining) {}
