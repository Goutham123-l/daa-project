async function findShortestPath() {
    const edges = document.getElementById("edgeInput").value.trim();
    const start = document.getElementById("start").value.trim();
    const end = document.getElementById("end").value.trim();

    if (!edges || !start) {
        alert("Please enter edges and start node!");
        return;
    }

    try {
        const response = await fetch("/shortest-path", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ edges, start, end })
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || "Unknown backend error");
        }

        let output = "";

        for (let node in data) {
            output += `<strong>${node}:</strong><br>`;
            output += `&nbsp;&nbsp;Distance = ${data[node].distance}<br>`;
            output += `&nbsp;&nbsp;Path = ${data[node].path.join(" &rarr; ")}<br><br>`;
        }

        document.getElementById("result").innerHTML = output;

    } catch (error) {
        console.error(error);
        alert("Error: " + error.message);
    }
}

function resetAll() {
    document.getElementById("edgeInput").value = "";
    document.getElementById("start").value = "";
    document.getElementById("end").value = "";
    document.getElementById("result").innerHTML = "";
}