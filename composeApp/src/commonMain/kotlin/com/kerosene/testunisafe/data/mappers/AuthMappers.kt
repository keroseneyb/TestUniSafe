package com.kerosene.testunisafe.data.mappers

import com.kerosene.testunisafe.data.dto.auth.AuthDto
import com.kerosene.testunisafe.data.dto.auth.RegistrationDto
import com.kerosene.testunisafe.domain.entity.auth.Auth
import com.kerosene.testunisafe.domain.entity.auth.Registration

fun AuthDto.toAuthKey(): Auth = Auth(key = key ?: "")

fun AuthDto.isSuccess(): Boolean = success == true

fun RegistrationDto.toRegKey(): Registration = Registration(key = key ?: "", success = success ?: false)

fun RegistrationDto.isSuccess(): Boolean = success == true