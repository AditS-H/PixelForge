package com.example.doubletap


import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var dpm: DevicePolicyManager
    private lateinit var compName: ComponentName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        compName = ComponentName(this, MyDeviceAdminReceiver::class.java)

        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            requestOverlayPermission()
        }

        findViewById<Button>(R.id.btnDeviceAdmin).setOnClickListener {
            requestDeviceAdmin()
        }

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                AlertDialog.Builder(this)
                    .setTitle("Overlay permission required")
                    .setMessage("Please grant 'Display over other apps' permission first.")
                    .setPositiveButton("Open settings") { _, _ -> requestOverlayPermission() }
                    .show()
                return@setOnClickListener
            }
            startService(Intent(this, GlobalDoubleTapService::class.java))
            finish() // optional: close activity so overlay stays running
        }

        findViewById<Button>(R.id.btnStop).setOnClickListener {
            stopService(Intent(this, GlobalDoubleTapService::class.java))
        }
    }

    private fun requestOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } else {
            AlertDialog.Builder(this)
                .setMessage("Overlay permission already granted.")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun requestDeviceAdmin() {
        if (dpm.isAdminActive(compName)) {
            AlertDialog.Builder(this)
                .setMessage("Device Admin already enabled. (Allows lockNow())")
                .setPositiveButton("OK", null)
                .show()
            return
        }
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName)
        intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Device admin is required to lock the screen from the app.")
        startActivity(intent)
    }
}
