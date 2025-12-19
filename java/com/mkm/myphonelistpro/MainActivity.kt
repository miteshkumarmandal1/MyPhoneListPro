package com.mkm.myphonelistpro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mkm.myphonelistpro.data.Contact
import com.mkm.myphonelistpro.data.ContactDatabase
import com.mkm.myphonelistpro.data.ContactRepository
import com.mkm.myphonelistpro.data.SettingsDataStore
import com.mkm.myphonelistpro.ui.components.BottomNavBar
import com.mkm.myphonelistpro.ui.components.HomeTopBar
import com.mkm.myphonelistpro.ui.screens.FavouriteScreen
import com.mkm.myphonelistpro.ui.screens.HomeScreen
import com.mkm.myphonelistpro.ui.screens.StatusScreen
import com.mkm.myphonelistpro.ui.viewmodel.ContactViewModel
import com.mkm.myphonelistpro.ui.viewmodel.ContactViewModelFactory
import com.mkm.myphonelistpro.utils.VcfUtils
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import android.app.role.RoleManager
import android.provider.Settings
import com.mkm.myphonelistpro.ui.viewmodel.PermissionsViewModel
import com.mkm.myphonelistpro.ui.viewmodel.PermissionsViewModelFactory
import com.mkm.myphonelistpro.utils.CallScreeningStore
import androidx.core.net.toUri


class MainActivity : ComponentActivity() {

    private lateinit var requestRoleLauncher: ActivityResultLauncher<Intent>
    private lateinit var permissionsViewModel_: PermissionsViewModel
    private lateinit var overlayPermissionLauncher: ActivityResultLauncher<Intent>
    lateinit var contactViewModel_: ContactViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overlayPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            // Check if overlay permission granted
            if (Settings.canDrawOverlays(this)) {
                // Permission granted, proceed
            } else {
                // Permission denied, handle accordingly
            }
        }
        // Ask for Overlay permission once
        askOverlayPermission()
        // Get Application instance
        val app = application as MyApp

        // Permissions ViewModel
        val permissionsViewModel: PermissionsViewModel by viewModels {
            PermissionsViewModelFactory(app.callScreeningStore)
        }

        // Contact ViewModel
        val contactViewModel: ContactViewModel by viewModels {
            ContactViewModelFactory(app.repository)
        }

        contactViewModel_ = contactViewModel
        permissionsViewModel_ = permissionsViewModel

        setContent {
            MyPhoneListProApp(contactViewModel, permissionsViewModel)
        }



        // Setup role request launcher
        requestRoleLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                permissionsViewModel.updateCallScreeningStatus(true)
                Toast.makeText(this, "Now this App is able to screen your calls", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Call Screening Permission Denied", Toast.LENGTH_LONG).show()
            }
        }

        val roleManager = getSystemService(RoleManager::class.java)

        if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
            !roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {

            val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
            requestRoleLauncher.launch(intent)

        } else {
            permissionsViewModel.updateCallScreeningStatus(true)
        }
    }


    private fun askOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            overlayPermissionLauncher.launch(intent)
        }
    }



    // ✅ Launchers for import/export
    private val importVcfLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { importFromVcf(it) }
        }

    private val exportVcfLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("text/x-vcard")) { uri ->
            uri?.let { exportToVcf(it) }
        }

    // 🟢 Called when "Import" pressed
    fun startImport() {
        importVcfLauncher.launch(arrayOf("text/x-vcard"))
    }

    // 🟢 Called when "Export" pressed
    fun startExport() {
        exportVcfLauncher.launch("contacts_export.vcf")
    }

    // ✅ Import logic
    private fun importFromVcf(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri) ?: return
            val reader = BufferedReader(InputStreamReader(inputStream))
            val vcfText = reader.readText()
            reader.close()

            val contacts = VcfUtils.parseContactsFromVcf(vcfText)
            contacts.forEach { contactViewModel_.insertContact(it) }

            Toast.makeText(this, "Imported ${contacts.size} contacts", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Import failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // ✅ Export logic
    private fun exportToVcf(uri: Uri) {
        try {
            val contacts = contactViewModel_.getAllContactsBlocking() // Get contacts synchronously
            val vcfText = VcfUtils.generateVcf(contacts)

            contentResolver.openOutputStream(uri)?.use {
                it.write(vcfText.toByteArray())
            }

            Toast.makeText(this, "Contacts exported successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }


    fun parseVcfContact(uri: Uri): Contact? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val reader = BufferedReader(InputStreamReader(inputStream))
            val vcfContent = reader.readText()
            reader.close()

            val name = Regex("FN:(.*)").find(vcfContent)?.groupValues?.get(1)?.trim()
            val phone = Regex("TEL.*:(.*)").find(vcfContent)?.groupValues?.get(1)?.trim()

            if (!name.isNullOrEmpty() || !phone.isNullOrEmpty()) {
                Contact(
                    id = 0,
                    name = name ?: "",
                    number = phone ?: "",
                    isFavorite = false
                )
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun ensureOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                data = Uri.parse("package:$packageName")
            }
            startActivity(intent)
        }
    }


}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPhoneListProApp(viewModel: ContactViewModel, permissionsViewModel: PermissionsViewModel) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination?.route

    // 🧠 Store imported VCF contact
    var importedContact by rememberSaveable { mutableStateOf<Contact?>(null) }
    // ✅ Handle incoming VCF Intent
    val activity = context as MainActivity
    val intent = activity.intent
    LaunchedEffect(intent) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/x-vcard") {
            val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            uri?.let {
                importedContact = activity.parseVcfContact(it)
            }
        }
    }
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Menu",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                Divider()
                DrawerItem(title = "Export Contact") {
                    context.startExport()
                }
                DrawerItem(title = "Import Contact") {
                    context.startImport()
                }

            }
        }
    ) {
        Scaffold(
            topBar = {
                if (currentDestination == "home") {
                    // 🏠 Home-specific Top Bar: Search + Filter
                    HomeTopBar(
                        viewModel,
                        onMenuClick = {
                            scope.launch { drawerState.open() }
                        })
                } else {
                    // ✨ Default Top Bar for other screens
                    TopAppBar(
                        title = { Text("My Phone List Pro") },
                        navigationIcon = {
                            IconButton(onClick = {
                                scope.launch { drawerState.open() }
                            }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_menu),
                                    contentDescription = "Menu"
                                )
                            }
                        }
                    )
                }
            },
            bottomBar = {
                BottomNavBar(navController)
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("home") {
                    HomeScreen(
                        viewModel = viewModel,
                        importedContact = importedContact,
                        onImportedHandled = { importedContact = null } // ✅ reset once used
                    )
                }
                composable("favourite") { FavouriteScreen(viewModel) }
                composable("status") { StatusScreen(viewModel) }
            }
        }
    }
}


@Composable
fun DrawerItem(title: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Text(title)
    }
}
