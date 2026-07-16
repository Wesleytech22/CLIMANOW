package com.climanow

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Classe Application anotada com @HiltAndroidApp — ponto de entrada
 * do grafo de injeção de dependência do Hilt.
 */
@HiltAndroidApp
class ClimaNowApp : Application()
