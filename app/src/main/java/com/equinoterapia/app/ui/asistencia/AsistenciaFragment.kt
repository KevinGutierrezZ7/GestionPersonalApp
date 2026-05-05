package com.equinoterapia.app.ui.asistencia

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.equinoterapia.app.databinding.FragmentAsistenciaBinding
import com.google.android.gms.location.LocationServices
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AsistenciaFragment : Fragment() {

    private var ultimaHora = ""
    private var _binding: FragmentAsistenciaBinding? = null
    private val binding get() = _binding!!

    // CONFIGURACIÓN: Cambia esto por lo que escribiste en qr.io
    private val QR_TEXTO_ESPERADO = "Centro_Equinoterapia_UMSA_2026"
    private val asistenciaViewModel: AsistenciaViewModel by activityViewModels()

    // Coordenadas y radio pruebas
//    private val TARGET_LAT = -16.475105692172818
//    private val TARGET_LON = -68.11382411596179
//    private val RADIO_METROS = 50.0
    // Coordenadas y radio centro
    private val TARGET_LAT = -16.53890551423312
    private val TARGET_LON = -68.06620916517355
    private val RADIO_METROS = 70.0

    // Cliente de ubicación
    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(requireActivity())
    }

    // 1. Lanzador para el escáner de QR
    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
        val qrData = result.contents
        if (qrData != null) {
            validarUbicacionYRegistrar(qrData)
        } else {
            Toast.makeText(context, "Escaneo cancelado", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    // 2. Lanzador para permisos de ubicación
    private val requestPermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) checkGpsAndScan()
        else Toast.makeText(context, "Permiso de GPS necesario", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAsistenciaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initUI()
    }

    private fun initUI() {
        asistenciaViewModel.cargarUltimoEstado()
        //asistenciaViewModel.cargarHistorial()
        //initUIState()
        checkPermissionsAndStart()
    }

    private fun initUIState() {
        // 2. Observamos la lista de asistencias
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                asistenciaViewModel.listaAsistencias.collect { lista ->
                    val textoCompleto = StringBuilder()

                    // Ordenamos por ID descendente para ver lo más nuevo arriba
                    val listaOrdenada = lista.sortedByDescending { it.id }

                    for (item in listaOrdenada) {
                        textoCompleto.append("Fecha: ${item.fecha}\n")
                        textoCompleto.append("Entrada: ${item.horaEntrada ?: "--"}\n")
                        textoCompleto.append("Salida: ${item.horaSalida ?: "--"}\n")
                        textoCompleto.append("id:${item.id}\n")
                        textoCompleto.append("idUsuario:${item.idUsuario}\n")
                        textoCompleto.append("----------------------------\n")
                    }

                    binding.textView2.text = if (lista.isEmpty()) {
                        "Cargando historial o sin registros..."
                    } else {
                        textoCompleto.toString()
                    }
                }
            }
        }
    }

    private fun checkPermissionsAndStart() {
        // Al entrar, verificamos permisos
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            checkGpsAndScan()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun checkGpsAndScan() {
        val lm = requireContext().getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
        val gpsEnabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
        if (gpsEnabled) {
            iniciarEscaneo()
        } else {
            Toast.makeText(context, "Por favor, activa tu GPS/Ubicación", Toast.LENGTH_LONG).show()
            findNavController().popBackStack()
        }
    }

    private fun iniciarEscaneo() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Escanea el código QR de asistencia")
            setBeepEnabled(true)
            setOrientationLocked(false)
        }
        barcodeLauncher.launch(options)
    }

    @SuppressLint("MissingPermission")
    private fun validarUbicacionYRegistrar(qrLeido: String) {
        if (qrLeido != QR_TEXTO_ESPERADO) {
            Toast.makeText(context, "QR INCORRECTO", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }
        // Intentamos obtener la última ubicación
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                procesarDistancia(location)
            } else {
                // SI ES NULL: Forzamos una petición de ubicación nueva (esto evita ir a Maps)
                forceLocationUpdate()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun forceLocationUpdate() {
        val priority = com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY
        fusedLocationClient.getCurrentLocation(priority, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    procesarDistancia(location)
                } else {
                    Toast.makeText(context, "GPS inestable. Intenta de nuevo en un lugar abierto.", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
            }
    }

    private fun procesarDistancia(location: Location) {
        val results = FloatArray(1)
        Location.distanceBetween(location.latitude, location.longitude, TARGET_LAT, TARGET_LON, results)
        val metros = results[0]
        if (metros <= RADIO_METROS) {

            val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            ultimaHora = sdf.format(java.util.Date())

            // ACTUALIZAMOS EL VIEWMODEL
            asistenciaViewModel.registrarMarcado(ultimaHora)

            //Toast.makeText(context, "Registro exitoso", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(context, "FUERA DE RANGO", Toast.LENGTH_LONG).show()
        }
        //requireContext().applicationContext mejor opcion si y si solo si es una clase y no su frament layout
        findNavController().popBackStack() //*/*/*/*/*/*////*///*/*/*/*/**/*//*/*/*/*/* Fragment_asistencia.xml
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}