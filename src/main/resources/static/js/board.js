// TV board: flash and announce each newly called number, once.
(function () {
  let lastNumber = null;
  let firstCheck = true;   // first look at the page = don't announce
  let soundOn = false;

  const btn = document.getElementById("sound-btn");

  // Browsers don't label voices as male or female, so pick an English voice whose name is a known female
  // voice (Windows, Chrome, Mac/iPhone, Android), or says "Female". If none is installed, use the
  // default English voice.
  const FEMALE_VOICES = [
    "zira", "aria", "jenny", "hazel", "susan", "catherine", "natasha", "rosa",  // Windows (Microsoft)
    "google us english", "google uk english female",                           // Chrome
    "samantha", "karen", "moira", "tessa", "victoria", "fiona", "serena",       // Mac and iPhone
    "en-us-x-sfg", "en-us-x-iob", "en-us-x-iog", "en-us-x-tpc", "en-us-x-tpf"   // Android
  ];
  let voice = null;

  function pickVoice() {
    if (!("speechSynthesis" in window)) return;
    const english = window.speechSynthesis.getVoices().filter(function (v) { return /^en/i.test(v.lang); });
    function named(v, words) {
      const name = v.name.toLowerCase();
      return words.some(function (w) { return name.includes(w); });
    }
    voice = english.find(function (v) { return named(v, FEMALE_VOICES) || /female/i.test(v.name); }) || null;
  }

  if ("speechSynthesis" in window) {
    pickVoice();
    window.speechSynthesis.addEventListener("voiceschanged", pickVoice);   // Chrome loads voices later
  }

  function speak(text) {
    if (!("speechSynthesis" in window)) return;
    window.speechSynthesis.cancel();
    const u = new SpeechSynthesisUtterance(text);
    if (voice) u.voice = voice;
    u.lang = voice ? voice.lang : "en-US";
    u.rate = 0.9;
    window.speechSynthesis.speak(u);
  }

  // "C-003" -> "C 0 0 3" so the voice reads it character by character
  function spellOut(number) {
    return number.replace(/[^A-Za-z0-9]/g, "").split("").join(" ");
  }

  function check() {
    const panel = document.querySelector(".tv-serving");
    if (!panel) return;

    const hero = panel.querySelector(".tv-hero:not(.tv-hero--empty)");
    const number = hero ? hero.textContent.trim() : null;
    const counterEl = panel.querySelector(".tv-counter-no");
    const counter = counterEl ? counterEl.textContent.trim() : "";
    
    if (firstCheck) { firstCheck = false; lastNumber = number; return; }
    if (number === lastNumber) return;
    lastNumber = number;
    if (!number) return;                              // board went empty

    hero.classList.add("tv-hero--flash");
    if (soundOn) speak("Now serving " + spellOut(number) + ", Counter " + counter);
  }

  // The button turns the announcements on and off. Its label always says what a click will do.
  const labelOn = btn.textContent.trim();                                   // "Turn on sound"
  const labelOff = document.getElementById("sound-off").textContent.trim(); // "Turn off sound"
  btn.setAttribute("aria-pressed", "false");

  btn.addEventListener("click", function () {
    soundOn = !soundOn;
    btn.textContent = soundOn ? labelOff : labelOn;
    btn.setAttribute("aria-pressed", String(soundOn));
    btn.classList.toggle("tv-sound--on", soundOn);
    if (soundOn) {
      speak(" ");   // this click is the user gesture that unlocks speech
    } else if ("speechSynthesis" in window) {
      window.speechSynthesis.cancel();   // stop an announcement that is still speaking
    }
  });

  document.body.addEventListener("htmx:load", check);   // runs after every swap
  document.addEventListener("DOMContentLoaded", check);
})();
