package com.decoutkhanqindev.hoadang.core.domain.calendar

enum class Can { GIAP, AT, BINH, DINH, MAU, KY, CANH, TAN, NHAM, QUY }

enum class Chi { RAT, OX, TIGER, CAT, DRAGON, SNAKE, HORSE, GOAT, MONKEY, ROOSTER, DOG, PIG }

data class CanChi(val can: Can, val chi: Chi)
