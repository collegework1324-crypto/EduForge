/* EduForge Client-side Utilities */

document.addEventListener('DOMContentLoaded', () => {
    // MCQ Option Selection UI
    const optionCards = document.querySelectorAll('.option-card');
    optionCards.forEach(card => {
        card.addEventListener('click', () => {
            const parent = card.closest('.options-grid');
            if (parent) {
                parent.querySelectorAll('.option-card').forEach(c => c.classList.remove('selected'));
                card.classList.add('selected');
                const radio = card.querySelector('input[type="radio"]');
                if (radio) radio.checked = true;
            }
        });
    });

    // Quick Tab Switching
    const tabButtons = document.querySelectorAll('.tab-btn');
    tabButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            const targetTab = btn.getAttribute('data-tab');
            if (targetTab) {
                document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
                document.querySelectorAll('.tab-content').forEach(c => c.style.display = 'none');
                btn.classList.add('active');
                const content = document.getElementById(targetTab);
                if (content) content.style.display = 'block';
            }
        });
    });

    // Test Timer Initialization
    const timerElement = document.getElementById('testTimer');
    if (timerElement) {
        let durationMinutes = parseInt(timerElement.getAttribute('data-minutes') || '15', 10);
        let timeRemainingSeconds = durationMinutes * 60;
        const timeTakenInput = document.getElementById('timeTakenSeconds');
        const testForm = document.getElementById('testForm');

        const interval = setInterval(() => {
            timeRemainingSeconds--;
            let mins = Math.floor(timeRemainingSeconds / 60);
            let secs = timeRemainingSeconds % 60;
            timerElement.textContent = (mins < 10 ? '0' : '') + mins + ':' + (secs < 10 ? '0' : '') + secs;

            if (timeTakenInput) {
                timeTakenInput.value = (durationMinutes * 60) - timeRemainingSeconds;
            }

            if (timeRemainingSeconds <= 0) {
                clearInterval(interval);
                alert('Time limit reached! Submitting test automatically.');
                if (testForm) testForm.submit();
            }
        }, 1000);
    }
});
