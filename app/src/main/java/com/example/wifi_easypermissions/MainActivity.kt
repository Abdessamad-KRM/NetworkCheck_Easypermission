package com.example.wifi_easypermissions

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import pub.devrel.easypermissions.AfterPermissionGranted
import pub.devrel.easypermissions.EasyPermissions

class MainActivity : AppCompatActivity(), EasyPermissions.PermissionCallbacks {

    private lateinit var tvStatus: TextView
    private lateinit var connectivityManager: ConnectivityManager

    companion object {
        private const val RC_NETWORK_PERMS = 100
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            runOnUiThread {
                tvStatus.text = "✅ Connecté à Internet"
            }
        }

        override fun onLost(network: Network) {
            runOnUiThread {
                tvStatus.text = "❌ Connexion perdue"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // Vérifie les permissions au démarrage
        requestNetworkPermissions()
    }

    @AfterPermissionGranted(RC_NETWORK_PERMS)
    private fun requestNetworkPermissions() {
        val perms = arrayOf(
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.ACCESS_WIFI_STATE
        )

        if (EasyPermissions.hasPermissions(this, *perms)) {
            // Si les permissions sont accordées, on met à jour le statut
            updateNetworkStatus()
        } else {
            // Sinon, on les demande à l'utilisateur
            EasyPermissions.requestPermissions(
                this,
                "Cette application a besoin d'accéder à l'état du réseau pour fonctionner correctement.",
                RC_NETWORK_PERMS,
                *perms
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        // Quand les permissions sont accordées
        updateNetworkStatus()
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        tvStatus.text = "⚠️ Permissions réseau refusées"
    }

    override fun onStart() {
        super.onStart()
        if (EasyPermissions.hasPermissions(
                this,
                Manifest.permission.ACCESS_NETWORK_STATE,
                Manifest.permission.ACCESS_WIFI_STATE
            )
        ) {
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
        }
    }

    override fun onStop() {
        super.onStop()
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun updateNetworkStatus() {
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)

        val connected = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        tvStatus.text = if (connected) {
            "✅ Connecté à Internet"
        } else {
            "❌ Non connecté à Internet"
        }
    }
}