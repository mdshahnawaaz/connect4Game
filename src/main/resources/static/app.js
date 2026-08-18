const ROWS = 6;
const COLUMNS = 7;

const state = {
    gameId: null,
    board: Array.from({ length: ROWS }, () => Array(COLUMNS).fill(0)),
    currentUser: 1,
    finished: false
};

const boardElement = document.getElementById("board");
const columnControls = document.getElementById("columnControls");
const gameIdElement = document.getElementById("gameId");
const currentTurnElement = document.getElementById("currentTurn");
const backendStatusElement = document.getElementById("backendStatus");
const gameMessageElement = document.getElementById("gameMessage");
const apiLogElement = document.getElementById("apiLog");
const playerOneCard = document.getElementById("playerOneCard");
const playerTwoCard = document.getElementById("playerTwoCard");

document.getElementById("newGameButton").addEventListener("click", startGame);
document.getElementById("refreshButton").addEventListener("click", refreshState);

function createBoard() {
    boardElement.innerHTML = "";
    columnControls.innerHTML = "";

    for (let column = 0; column < COLUMNS; column++) {
        const button = document.createElement("button");
        button.className = "column-button";
        button.type = "button";
        button.textContent = String(column + 1);
        button.setAttribute("aria-label", `Drop in column ${column + 1}`);
        button.addEventListener("click", () => playMove(column));
        columnControls.appendChild(button);
    }

    for (let visualRow = ROWS - 1; visualRow >= 0; visualRow--) {
        for (let column = 0; column < COLUMNS; column++) {
            const cell = document.createElement("div");
            cell.className = "cell";
            cell.dataset.row = String(visualRow);
            cell.dataset.column = String(column);
            cell.innerHTML = '<span class="disc"></span>';
            boardElement.appendChild(cell);
        }
    }
}

async function startGame() {
    setBusy(true);
    try {
        const game = await requestJson("/startGame");
        state.gameId = game.gameId;
        state.board = Array.from({ length: ROWS }, () => Array(COLUMNS).fill(0));
        state.currentUser = 1;
        state.finished = false;
        addLog("GET /startGame", "Backend created a new game", false);
        setMessage("Game started. User 1 plays first.");
        render();
    } catch (error) {
        handleError("GET /startGame", error);
    } finally {
        setBusy(false);
    }
}

async function playMove(column) {
    if (!state.gameId || state.finished) {
        return;
    }

    setBusy(true);
    try {
        const result = await requestJson("/playGame", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                gameId: state.gameId,
                userId: state.currentUser,
                column,
                row: 0
            })
        });

        state.board = result.board;
        state.finished = Boolean(result.winner || result.draw);
        state.currentUser = state.finished ? state.currentUser : state.currentUser === 1 ? 2 : 1;

        addLog("POST /playGame", result.message, false);
        setMessage(result.message);
        render();
    } catch (error) {
        handleError("POST /playGame", error);
    } finally {
        setBusy(false);
    }
}

async function refreshState() {
    if (!state.gameId) {
        setMessage("Start a game before refreshing state.");
        return;
    }

    setBusy(true);
    try {
        const result = await requestJson(`/gameData?gameId=${state.gameId}`);
        state.board = result.board;
        state.finished = Boolean(result.winner || result.draw);
        addLog("GET /gameData", result.message, false);
        setMessage(result.message);
        render();
    } catch (error) {
        handleError("GET /gameData", error);
    } finally {
        setBusy(false);
    }
}

async function requestJson(url, options = {}) {
    const response = await fetch(url, options);
    const payload = await response.json().catch(() => ({}));
    if (!response.ok) {
        throw new Error(payload.error || `Request failed with status ${response.status}`);
    }
    return payload;
}

function render() {
    gameIdElement.textContent = state.gameId ? `#${state.gameId}` : "Not started";
    currentTurnElement.textContent = state.finished ? "Finished" : `User ${state.currentUser}`;
    backendStatusElement.textContent = state.gameId ? "Connected" : "Waiting";

    playerOneCard.classList.toggle("active", state.currentUser === 1 && !state.finished);
    playerTwoCard.classList.toggle("active", state.currentUser === 2 && !state.finished);

    document.querySelectorAll(".cell").forEach((cell) => {
        const row = Number(cell.dataset.row);
        const column = Number(cell.dataset.column);
        const owner = state.board[row][column];
        const disc = cell.querySelector(".disc");
        disc.className = "disc";
        if (owner === 1) {
            disc.classList.add("green");
        }
        if (owner === 2) {
            disc.classList.add("yellow");
        }
    });

    const controlsDisabled = !state.gameId || state.finished;
    document.querySelectorAll(".column-button").forEach((button, index) => {
        button.disabled = controlsDisabled || state.board[ROWS - 1][index] !== 0;
    });
}

function setBusy(isBusy) {
    backendStatusElement.textContent = isBusy ? "Checking..." : state.gameId ? "Connected" : "Waiting";
}

function setMessage(message) {
    gameMessageElement.textContent = message;
}

function handleError(endpoint, error) {
    backendStatusElement.textContent = "Error";
    setMessage(error.message);
    addLog(endpoint, error.message, true);
}

function addLog(endpoint, message, isError) {
    const entry = document.createElement("div");
    entry.className = `log-entry${isError ? " error" : ""}`;
    entry.innerHTML = `<strong>${endpoint}</strong><span>${message}</span>`;
    apiLogElement.prepend(entry);

    while (apiLogElement.children.length > 8) {
        apiLogElement.removeChild(apiLogElement.lastElementChild);
    }
}

createBoard();
render();
