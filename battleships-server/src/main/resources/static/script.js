const boardElement = document.getElementById('board');
const targetInput = document.getElementById('target-input');
const fireButton = document.getElementById('fire-button');
const messageElement = document.getElementById('message');
const shipsRemainingElement = document.getElementById('remaining-count');
const sunkMessageElement = document.getElementById('sunk-message');

let gameId = null;

function initializeBoard() {
    for (let i = 0; i < 10; i++) {
        for (let j = 0; j < 10; j++) {
            const cell = document.createElement('div');
            cell.className = 'cell';
            cell.dataset.row = i;
            cell.dataset.col = j;

            cell.addEventListener('click', () => {
                const rowLabel = String.fromCharCode('A'.charCodeAt(0) + i);
                const colLabel = j + 1;
                const target = `${rowLabel}${colLabel}`;
                targetInput.value = target;
            });

            boardElement.appendChild(cell);
        }
    }
}

async function fireAtTarget(target) {
    try {
        const response = await fetch(`/api/games/${gameId}`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ target }),
        });

        if (!response.ok) {
            throw new Error('Failed to fire at target');
        }

        const data = await response.json();
        console.log("Server response:", data);
        updateBoard(data.result.consequence, target);


        const messageParts = data.message.split("|sunkCount:");
        const sunkCount = messageParts.length > 1 ? parseInt(messageParts[1], 10) : 0;
        const totalShips = 10;
        const remainingShips = totalShips - sunkCount;


        console.log("Message from server:", data.message);
        console.log("Extracted sunkCount:", sunkCount);
        console.log("Remaining ships:", remainingShips);


        messageElement.textContent = messageParts[0];
        shipsRemainingElement.textContent = remainingShips;

        if (data.result.consequence === 'sunk') {
            sunkMessageElement.textContent = `You sunk a ship!`;
            setTimeout(() => {
                sunkMessageElement.textContent = '';
            }, 3000);
        }

        if (data.result.consequence === 'sunk' && !data.result.shipLeft) {
            messageElement.textContent = 'All ships sunk! You win!';
        }
    } catch (error) {
        console.error('Error:', error);
        messageElement.textContent = 'Error: ' + error.message;
    }
}

function updateBoard(consequence, target) {
    console.log("Updating board for target:", target, "Consequence:", consequence); // Log the target and consequence
    const row = target.charCodeAt(0) - 'A'.charCodeAt(0);
    const col = parseInt(target.substring(1)) - 1;
    const cell = document.querySelector(`.cell[data-row="${row}"][data-col="${col}"]`);

    if (!cell) {
        console.error("Cell not found for target:", target);
        return;
    }

    if (consequence === 'miss') {
        cell.classList.add('miss');
    } else if (consequence === 'hit' || consequence === 'sunk') {
        cell.classList.add('hit');
    }
}

async function startGame() {
    try {
        const response = await fetch('/api/games', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ clientName: 'Player1', gameNumber: 1 }),
        });

        if (!response.ok) {
            throw new Error('Failed to start game');
        }

        const data = await response.json();
        gameId = data.gameId;
        messageElement.textContent = 'Game started!';
    } catch (error) {
        console.error('Error:', error);
        messageElement.textContent = 'Error: ' + error.message;
    }
}

fireButton.addEventListener('click', () => {
    const target = targetInput.value.toUpperCase();
    if (/^[A-J]([1-9]|10)$/.test(target)) {
        fireAtTarget(target);
        targetInput.value = '';
    } else {
        messageElement.textContent = 'Invalid target!';
    }
});

initializeBoard();
startGame();