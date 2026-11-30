async function checkStatus() {
    const status = document.getElementById("status");
    try {
        const response = await fetch("/api/status");
        if (!response.ok) throw new Error("Status request failed");
        const data = await response.json();
        status.textContent = data.status === "UP" ? "Online" : "Unknown";
    } catch {
        status.textContent = "Unavailable";
    }
}
checkStatus();
