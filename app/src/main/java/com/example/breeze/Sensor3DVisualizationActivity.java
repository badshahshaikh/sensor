package com.example.breeze;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Sensor3DVisualizationActivity extends AppCompatActivity implements SensorEventListener {

    private WebView webView;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor gyroscope;

    private TextView accelText, gyroText;

    // Sensor values
    private float accelX = 0, accelY = 0, accelZ = 0;
    private float gyroX = 0, gyroY = 0, gyroZ = 0;

    // Rotation angles
    private float rotationX = 0, rotationY = 0, rotationZ = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_3d_visualization);

        // Initialize views
        webView = findViewById(R.id.webview_3d);
        accelText = findViewById(R.id.tv_accel_values);
        gyroText = findViewById(R.id.tv_gyro_values);

        // Setup WebView
        setupWebView();

        // Initialize sensors
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
    }

    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);

        // Add JavaScript interface to communicate between Java and JavaScript
        webView.addJavascriptInterface(new WebAppInterface(), "Android");

        // Load the HTML with Three.js
        webView.loadData(getThreeJsHTML(), "text/html", "UTF-8");
    }

    private String getThreeJsHTML() {
        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n" +
                "    <style>\n" +
                "        body { margin: 0; overflow: hidden; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }\n" +
                "        canvas { display: block; }\n" +
                "        #info {\n" +
                "            position: absolute;\n" +
                "            top: 20px;\n" +
                "            left: 20px;\n" +
                "            color: white;\n" +
                "            font-family: Arial, sans-serif;\n" +
                "            font-size: 14px;\n" +
                "            text-shadow: 2px 2px 4px rgba(0,0,0,0.5);\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div id='info'>3D Sensor Visualization</div>\n" +
                "    <script src='https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js'></script>\n" +
                "    <script>\n" +
                "        let scene, camera, renderer, phone, grid, axes;\n" +
                "        let targetRotationX = 0, targetRotationY = 0, targetRotationZ = 0;\n" +
                "\n" +
                "        function init() {\n" +
                "            // Scene\n" +
                "            scene = new THREE.Scene();\n" +
                "            scene.fog = new THREE.Fog(0x667eea, 10, 50);\n" +
                "\n" +
                "            // Camera\n" +
                "            camera = new THREE.PerspectiveCamera(75, window.innerWidth / window.innerHeight, 0.1, 1000);\n" +
                "            camera.position.set(0, 3, 8);\n" +
                "            camera.lookAt(0, 0, 0);\n" +
                "\n" +
                "            // Renderer\n" +
                "            renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });\n" +
                "            renderer.setSize(window.innerWidth, window.innerHeight);\n" +
                "            renderer.shadowMap.enabled = true;\n" +
                "            document.body.appendChild(renderer.domElement);\n" +
                "\n" +
                "            // Lights\n" +
                "            const ambientLight = new THREE.AmbientLight(0xffffff, 0.6);\n" +
                "            scene.add(ambientLight);\n" +
                "\n" +
                "            const directionalLight = new THREE.DirectionalLight(0xffffff, 0.8);\n" +
                "            directionalLight.position.set(10, 10, 5);\n" +
                "            directionalLight.castShadow = true;\n" +
                "            scene.add(directionalLight);\n" +
                "\n" +
                "            const pointLight1 = new THREE.PointLight(0xff6b6b, 1, 50);\n" +
                "            pointLight1.position.set(-5, 5, 5);\n" +
                "            scene.add(pointLight1);\n" +
                "\n" +
                "            const pointLight2 = new THREE.PointLight(0x4e54c8, 1, 50);\n" +
                "            pointLight2.position.set(5, 5, -5);\n" +
                "            scene.add(pointLight2);\n" +
                "\n" +
                "            // Create Phone Model\n" +
                "            const phoneGroup = new THREE.Group();\n" +
                "\n" +
                "            // Phone body\n" +
                "            const bodyGeometry = new THREE.BoxGeometry(2, 4, 0.3);\n" +
                "            const bodyMaterial = new THREE.MeshPhongMaterial({ \n" +
                "                color: 0x1a1a1a,\n" +
                "                shininess: 100,\n" +
                "                specular: 0x444444\n" +
                "            });\n" +
                "            const body = new THREE.Mesh(bodyGeometry, bodyMaterial);\n" +
                "            body.castShadow = true;\n" +
                "            phoneGroup.add(body);\n" +
                "\n" +
                "            // Phone screen\n" +
                "            const screenGeometry = new THREE.BoxGeometry(1.8, 3.6, 0.05);\n" +
                "            const screenMaterial = new THREE.MeshPhongMaterial({ \n" +
                "                color: 0x00aaff,\n" +
                "                emissive: 0x0066aa,\n" +
                "                shininess: 100\n" +
                "            });\n" +
                "            const screen = new THREE.Mesh(screenGeometry, screenMaterial);\n" +
                "            screen.position.z = 0.18;\n" +
                "            phoneGroup.add(screen);\n" +
                "\n" +
                "            // Camera notch\n" +
                "            const notchGeometry = new THREE.BoxGeometry(0.5, 0.1, 0.1);\n" +
                "            const notchMaterial = new THREE.MeshPhongMaterial({ color: 0x000000 });\n" +
                "            const notch = new THREE.Mesh(notchGeometry, notchMaterial);\n" +
                "            notch.position.set(0, 1.7, 0.2);\n" +
                "            phoneGroup.add(notch);\n" +
                "\n" +
                "            // Side buttons\n" +
                "            const buttonGeometry = new THREE.BoxGeometry(0.1, 0.3, 0.05);\n" +
                "            const buttonMaterial = new THREE.MeshPhongMaterial({ color: 0x333333 });\n" +
                "            const button = new THREE.Mesh(buttonGeometry, buttonMaterial);\n" +
                "            button.position.set(1.05, 0.5, 0);\n" +
                "            phoneGroup.add(button);\n" +
                "\n" +
                "            phone = phoneGroup;\n" +
                "            scene.add(phone);\n" +
                "\n" +
                "            // Grid helper\n" +
                "            grid = new THREE.GridHelper(20, 20, 0xff6b6b, 0x4e54c8);\n" +
                "            grid.position.y = -3;\n" +
                "            scene.add(grid);\n" +
                "\n" +
                "            // Axes helper\n" +
                "            axes = new THREE.AxesHelper(5);\n" +
                "            scene.add(axes);\n" +
                "\n" +
                "            // Add particles\n" +
                "            addParticles();\n" +
                "\n" +
                "            // Handle window resize\n" +
                "            window.addEventListener('resize', onWindowResize, false);\n" +
                "\n" +
                "            animate();\n" +
                "        }\n" +
                "\n" +
                "        function addParticles() {\n" +
                "            const particlesGeometry = new THREE.BufferGeometry();\n" +
                "            const particleCount = 200;\n" +
                "            const positions = new Float32Array(particleCount * 3);\n" +
                "\n" +
                "            for (let i = 0; i < particleCount * 3; i++) {\n" +
                "                positions[i] = (Math.random() - 0.5) * 30;\n" +
                "            }\n" +
                "\n" +
                "            particlesGeometry.setAttribute('position', new THREE.BufferAttribute(positions, 3));\n" +
                "            const particlesMaterial = new THREE.PointsMaterial({\n" +
                "                color: 0xffffff,\n" +
                "                size: 0.1,\n" +
                "                transparent: true,\n" +
                "                opacity: 0.6\n" +
                "            });\n" +
                "\n" +
                "            const particles = new THREE.Points(particlesGeometry, particlesMaterial);\n" +
                "            scene.add(particles);\n" +
                "        }\n" +
                "\n" +
                "        function updateRotation(x, y, z) {\n" +
                "            targetRotationX = x;\n" +
                "            targetRotationY = y;\n" +
                "            targetRotationZ = z;\n" +
                "        }\n" +
                "\n" +
                "        function animate() {\n" +
                "            requestAnimationFrame(animate);\n" +
                "\n" +
                "            // Smooth rotation interpolation\n" +
                "            phone.rotation.x += (targetRotationX - phone.rotation.x) * 0.1;\n" +
                "            phone.rotation.y += (targetRotationY - phone.rotation.y) * 0.1;\n" +
                "            phone.rotation.z += (targetRotationZ - phone.rotation.z) * 0.1;\n" +
                "\n" +
                "            // Rotate grid slowly\n" +
                "            grid.rotation.y += 0.001;\n" +
                "\n" +
                "            renderer.render(scene, camera);\n" +
                "        }\n" +
                "\n" +
                "        function onWindowResize() {\n" +
                "            camera.aspect = window.innerWidth / window.innerHeight;\n" +
                "            camera.updateProjectionMatrix();\n" +
                "            renderer.setSize(window.innerWidth, window.innerHeight);\n" +
                "        }\n" +
                "\n" +
                "        init();\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void showToast(String message) {
            // Can be used for debugging
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            accelX = event.values[0];
            accelY = event.values[1];
            accelZ = event.values[2];

            // Update text display
            runOnUiThread(() -> {
                accelText.setText(String.format("Accelerometer\nX: %.2f  Y: %.2f  Z: %.2f",
                        accelX, accelY, accelZ));
            });

            // Convert accelerometer to rotation for visualization
            rotationY = (float) Math.atan2(accelX, Math.sqrt(accelY * accelY + accelZ * accelZ));
            rotationX = (float) Math.atan2(accelY, Math.sqrt(accelX * accelX + accelZ * accelZ));

        } else if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            gyroX = event.values[0];
            gyroY = event.values[1];
            gyroZ = event.values[2];

            // Update text display
            runOnUiThread(() -> {
                gyroText.setText(String.format("Gyroscope\nX: %.2f  Y: %.2f  Z: %.2f",
                        gyroX, gyroY, gyroZ));
            });

            // Integrate gyroscope for smooth rotation
            float deltaTime = 0.05f;
            rotationZ += gyroZ * deltaTime;
        }

        // Update 3D model rotation
        updateWebViewRotation();
    }

    private void updateWebViewRotation() {
        runOnUiThread(() -> {
            String javascript = String.format("updateRotation(%f, %f, %f);",
                    rotationX, rotationY, rotationZ);
            webView.evaluateJavascript(javascript, null);
        });
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        }
        if (gyroscope != null) {
            sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }
}