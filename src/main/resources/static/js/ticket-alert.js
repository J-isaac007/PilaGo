// "Your turn" alert: chime + vibration + tab title, once, when the ticket becomes called.
// The chime and vibration only happen while sound is on; the tab title always changes.
(function () {
  const originalTitle = document.title;
  let wasCalled = null;   // null = haven't looked yet
  let audioCtx = null;
  let soundOn = false;

  const btn = document.getElementById("sound-btn");
  const titleText = document.getElementById("turn-title").textContent.trim();

  function chime() {
    if (!audioCtx) return;
    const t0 = audioCtx.currentTime;
    [660, 880].forEach(function (freq, i) {
      const start = t0 + i * 0.25;
      const osc = audioCtx.createOscillator();
      const gain = audioCtx.createGain();
      osc.type = "sine";
      osc.frequency.value = freq;
      gain.gain.setValueAtTime(0.0001, start);
      gain.gain.exponentialRampToValueAtTime(0.4, start + 0.02);
      gain.gain.exponentialRampToValueAtTime(0.0001, start + 0.5);
      osc.connect(gain);
      gain.connect(audioCtx.destination);
      osc.start(start);
      osc.stop(start + 0.55);
    });
  }

  function vibrate() {
    if (navigator.vibrate) navigator.vibrate([300, 150, 300]);   // not supported on iPhone
  }

  function check() {
    const called = !!document.querySelector(".pg-ticket--called");

    if (wasCalled === null) {            // first look: set the baseline, no alert
      wasCalled = called;
      if (called) document.title = titleText;
      return;
    }
    if (called === wasCalled) return;    // no change: do nothing
    wasCalled = called;

    if (called) {
      document.title = titleText;
      if (soundOn) {
        chime();
        vibrate();
      }
    } else {
      document.title = originalTitle;
    }
  }

  // The button turns the alert sound on and off. Its label always says what a tap will do.
  if (btn) {
    const labelOn = btn.textContent.trim();                                   // "Turn on sound"
    const labelOff = document.getElementById("sound-off").textContent.trim(); // "Turn off sound"
    btn.setAttribute("aria-pressed", "false");

    btn.addEventListener("click", function () {
      soundOn = !soundOn;
      btn.textContent = soundOn ? labelOff : labelOn;
      btn.setAttribute("aria-pressed", String(soundOn));
      if (!soundOn) return;
      const AC = window.AudioContext || window.webkitAudioContext;
      if (AC) {
        audioCtx = audioCtx || new AC();
        audioCtx.resume();               // this tap unlocks sound
        chime();                         // plays once so the resident hears it works
      }
      vibrate();
    });
  }

  document.body.addEventListener("htmx:load", check);   // runs after every refresh
  document.addEventListener("DOMContentLoaded", check);
})();
