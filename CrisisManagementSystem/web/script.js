function openAdmin() {
    document.getElementById("adminSection").classList.remove("hidden");
    document.getElementById("userSection").classList.add("hidden");
}

function openUser() {
    document.getElementById("userSection").classList.remove("hidden");
    document.getElementById("adminSection").classList.add("hidden");

    loadEvents();
    loadResources();
}

/* SHOW FORMS */
function showForm(type) {
    let form = document.getElementById("formSection");
    form.classList.remove("hidden");

    if (type === "event") {
        form.innerHTML = `
            <input id="type" placeholder="Type"><br>
            <input id="loc" placeholder="Location"><br>
            <input id="sev" placeholder="Severity"><br>
            <button onclick="addEvent()">Submit</button>
        `;
    }

    if (type === "resource") {
        form.innerHTML = `
            <input id="name" placeholder="Name"><br>
            <input id="loc" placeholder="Location"><br>
            <input id="typeR" placeholder="Type"><br>
            <button onclick="addResource()">Submit</button>
        `;
    }
}

/* ADD EVENT */
async function addEvent() {
    let t = document.getElementById("type").value;
    let l = document.getElementById("loc").value;
    let s = document.getElementById("sev").value;

    await fetch("http://localhost:5000", {
        method: "POST",
        body: `ADD_EVENT|${t}|${l}|${s}`
    });

    alert("Event Added");
}

/* LOAD EVENTS */
async function loadEvents() {
    let res = await fetch("http://localhost:5000", {
        method: "POST",
        body: "GET_EVENTS"
    });

    let text = await res.text();
    let container = document.getElementById("eventsList");
    container.innerHTML = "";

    text.split("\n").forEach(line => {
        if (!line) return;

        let card = document.createElement("div");
        card.className = "event-card";

        card.innerHTML = `<p>${line}</p>`;
        container.appendChild(card);
    });
}

/* ADD RESOURCE */
async function addResource() {
    let n = document.getElementById("name").value;
    let l = document.getElementById("loc").value;
    let t = document.getElementById("typeR").value;

    await fetch("http://localhost:5000", {
        method: "POST",
        body: `ADD_RESOURCE|${n}|${l}|${t}`
    });

    alert("Resource Added");
}

/* LOAD RESOURCES */
async function loadResources() {
    let res = await fetch("http://localhost:5000", {
        method: "POST",
        body: "GET_RESOURCES"
    });

    let text = await res.text();
    let table = document.getElementById("resourceTable");

    table.innerHTML = "<tr><th>Name</th><th>Location</th><th>Type</th></tr>";

    text.split("\n").forEach(line => {
        if (!line) return;

        let parts = line.split("|");

        table.innerHTML += `
            <tr>
                <td>${parts[0]}</td>
                <td>${parts[1]}</td>
                <td>${parts[2]}</td>
            </tr>
        `;
    });
}