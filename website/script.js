const logBox = document.getElementById("logs");

function log(message) {
  const p = document.createElement("p");
  p.textContent = new Date().toLocaleTimeString() + " - " + message;
  logBox.prepend(p);
}

document.getElementById("device").textContent =
  navigator.userAgent;

if (navigator.getBattery) {
  navigator.getBattery().then(b => {
    document.getElementById("battery").textContent =
      Math.round(b.level * 100) + "%";
  }).catch(() => {
    document.getElementById("battery").textContent = "Unavailable";
  });
} else {
  document.getElementById("battery").textContent = "Unavailable";
}

async function checkCamera() {
  if (!navigator.mediaDevices?.getUserMedia) {
    document.getElementById("camera").textContent = "HTTPS required";
    return;
  }

  try {
    const stream = await navigator.mediaDevices.getUserMedia({
      video: true
    });
    stream.getTracks().forEach(track => track.stop());
    document.getElementById("camera").textContent =
      "Permission granted";
    log("Camera permission granted");
  } catch {
    document.getElementById("camera").textContent =
      "Permission denied or unavailable";
    log("Camera permission not granted");
  }
}

function checkLocation() {
  if (!navigator.geolocation) {
    document.getElementById("location").textContent = "Unavailable";
    return;
  }

  navigator.geolocation.getCurrentPosition(position => {
    document.getElementById("location").textContent =
      position.coords.latitude.toFixed(5) + ", " +
      position.coords.longitude.toFixed(5);
    log("Location shared with this page");
  }, () => {
    document.getElementById("location").textContent =
      "Permission denied or unavailable";
    log("Location permission not granted");
  });
}

log("Security dashboard ready");
