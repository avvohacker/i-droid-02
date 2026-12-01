(() => {
  "use strict";

  const doc = document;
  const $ = (selector, scope = doc) => scope.querySelector(selector);
  const $$ = (selector, scope = doc) => Array.from(scope.querySelectorAll(selector));

  /* ----------------------------------------------------------------------
     Footer year
     ---------------------------------------------------------------------- */

  const year = $("#year");
  if (year) year.textContent = String(new Date().getFullYear());

  /* ----------------------------------------------------------------------
     Header and scroll progress
     ---------------------------------------------------------------------- */

  const header = $("#site-header");
  const progressBar = $(".scroll-progress");

  const onScroll = () => {
    const y = window.scrollY;
    if (header) header.classList.toggle("is-scrolled", y > 16);

    if (progressBar) {
      const max = doc.documentElement.scrollHeight - window.innerHeight;
      progressBar.style.width = max > 0 ? `${Math.min(100, (y / max) * 100)}%` : "0%";
    }
  };

  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();

  /* ----------------------------------------------------------------------
     Mobile menu
     ---------------------------------------------------------------------- */

  const navToggle = $("#nav-toggle");
  const siteNav = $("#site-nav");

  const closeNav = () => {
    if (!navToggle || !siteNav) return;
    navToggle.setAttribute("aria-expanded", "false");
    siteNav.classList.remove("is-open");
    doc.body.classList.remove("nav-open");
  };

  if (navToggle && siteNav) {
    navToggle.addEventListener("click", () => {
      const open = navToggle.getAttribute("aria-expanded") === "true";
      navToggle.setAttribute("aria-expanded", String(!open));
      siteNav.classList.toggle("is-open", !open);
      doc.body.classList.toggle("nav-open", !open);
    });

    $$("a", siteNav).forEach((link) => link.addEventListener("click", closeNav));

    window.addEventListener("keydown", (event) => {
      if (event.key === "Escape") closeNav();
    });

    window.addEventListener("resize", () => {
      if (window.innerWidth > 900) closeNav();
    });
  }

  /* ----------------------------------------------------------------------
     Scrollspy
     ---------------------------------------------------------------------- */

  const navLinks = $$('.site-nav a[href^="#"]');
  const spySections = navLinks
    .map((link) => doc.getElementById(link.getAttribute("href").slice(1)))
    .filter(Boolean);

  if ("IntersectionObserver" in window && spySections.length) {
    const spy = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (!entry.isIntersecting) return;
          navLinks.forEach((link) => {
            link.classList.toggle(
              "is-active",
              link.getAttribute("href") === `#${entry.target.id}`
            );
          });
        });
      },
      { rootMargin: "-38% 0px -55% 0px", threshold: 0 }
    );

    spySections.forEach((section) => spy.observe(section));
  }

  /* ----------------------------------------------------------------------
     Reveal on scroll
     ---------------------------------------------------------------------- */

  const reveals = $$(".reveal");
  const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  if ("IntersectionObserver" in window && !reducedMotion) {
    const observer = new IntersectionObserver(
      (entries, obs) => {
        entries.forEach((entry) => {
          if (!entry.isIntersecting) return;
          entry.target.classList.add("is-visible");
          obs.unobserve(entry.target);
        });
      },
      { rootMargin: "0px 0px -7% 0px", threshold: 0.06 }
    );

    reveals.forEach((el) => observer.observe(el));
  } else {
    reveals.forEach((el) => el.classList.add("is-visible"));
  }

  /* ----------------------------------------------------------------------
     Interactive anatomy
     ---------------------------------------------------------------------- */

  const HARDWARE_DOC =
    "https://github.com/avvohacker/i-droid-02/blob/main/docs/02-hardware.md";

  const parts = {
    head: {
      index: "01 / 06",
      title: "Head",
      desc:
        "Two encoded axes: 13 pan positions and 5 tilt positions. The head also houses the sound follower and the LEDs that give the robot its expression.",
      specs: ["MC68HC908AP8", "13 pan · 5 tilt", "2 encoders"],
      link: HARDWARE_DOC,
    },
    eyes: {
      index: "02 / 06",
      title: "Eyes and ears",
      desc:
        "Six RGB LEDs in the eyes (three per side) and two cyan bars in the ears. Four microphones handle voice recognition and work out where a sound is coming from.",
      specs: ["6 eye LEDs", "4 microphones", "Sound follower"],
      link: HARDWARE_DOC,
    },
    camera: {
      index: "03 / 06",
      title: "Camera",
      desc:
        "Sino-Pro SP2030x CMOS sensor, 0.3 megapixels. Maximum resolution 640×480, standard 160×120: video travels over Bluetooth, so the frame rate is what it is.",
      specs: ["SP2030x", "0.3 MP", "160×120 typical"],
      link: HARDWARE_DOC,
    },
    torso: {
      index: "04 / 06",
      title: "Trunk and display",
      desc:
        "2×16 GDM1602H LCD, keyboard on the motherboard, touch sensor and three ultrasonic points. At the back there are six GPIO lines and a breadboard for custom circuits.",
      specs: ["2×16 LCD", "6 GPIO", "Breadboard"],
      link: HARDWARE_DOC,
    },
    arms: {
      index: "05 / 06",
      title: "Arms",
      desc:
        "Two actuated shoulders with sixteen positions each, passive elbows and a two-position hand. The gripper was the last component distributed with the partwork.",
      specs: ["2 actuated DOF", "16 positions", "2-pos. gripper"],
      link: HARDWARE_DOC,
    },
    base: {
      index: "06 / 06",
      title: "Base and wheels",
      desc:
        "Two driven wheels with encoders and a passive rear caster. Up to 30 cm/s without PID, 20 cm/s with PID. Three ultrasonic receivers and two infrared sensors look ahead.",
      specs: ["2 driven wheels", "30 cm/s", "3 US · 2 IR"],
      link: HARDWARE_DOC,
    },
  };

  const partButtons = $$(".hotspot");
  const partGroups = $$(".svg-robot .part");
  const panel = {
    index: $("#part-index"),
    title: $("#part-title"),
    desc: $("#part-desc"),
    specs: $("#part-specs"),
    link: $("#part-link"),
  };

  const setPart = (key) => {
    const data = parts[key];
    if (!data) return;

    partButtons.forEach((button) => {
      button.setAttribute("aria-pressed", String(button.dataset.part === key));
    });

    partGroups.forEach((group) => {
      const active = group.dataset.part === key;
      group.classList.toggle("is-active", active);
      group.setAttribute("aria-pressed", String(active));
    });

    if (panel.index) panel.index.textContent = data.index;
    if (panel.title) panel.title.textContent = data.title;
    if (panel.desc) panel.desc.textContent = data.desc;

    if (panel.specs) {
      const chips = data.specs.map((spec) => {
        const chip = doc.createElement("span");
        chip.textContent = spec;
        return chip;
      });
      panel.specs.replaceChildren(...chips);
    }

    if (panel.link) panel.link.href = data.link;
  };

  partButtons.forEach((button) => {
    button.addEventListener("click", () => setPart(button.dataset.part));
  });

  partGroups.forEach((group) => {
    group.setAttribute("tabindex", "0");
    group.setAttribute("role", "button");
    group.setAttribute("aria-pressed", String(group.dataset.part === "head"));
    group.setAttribute("aria-label", `Show ${parts[group.dataset.part]?.title || "module"}`);
    group.addEventListener("click", () => setPart(group.dataset.part));
    group.addEventListener("keydown", (event) => {
      if (event.key === "Enter" || event.key === " ") {
        event.preventDefault();
        setPart(group.dataset.part);
      }
    });
  });

  /* ----------------------------------------------------------------------
     Restoration checklist (localStorage)
     ---------------------------------------------------------------------- */

  const checklist = $$(".checklist input[type='checkbox']");
  const bar = $("#check-progress-bar");
  const label = $("#check-progress-label");
  const track = $("#check-progress");
  const reset = $("#reset-checks");
  const STORAGE_KEY = "idroid02-checklist-v1";

  const readState = () => {
    try {
      return JSON.parse(window.localStorage.getItem(STORAGE_KEY) || "{}");
    } catch (error) {
      return {};
    }
  };

  const writeState = () => {
    const state = {};
    checklist.forEach((box) => {
      state[box.dataset.check] = box.checked;
    });
    try {
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (error) {
      /* storage may be disabled: the checklist still works */
    }
  };

  const updateChecklist = () => {
    const done = checklist.filter((box) => box.checked).length;
    const total = checklist.length;

    if (label) label.textContent = `${done} / ${total}`;
    if (bar) bar.style.width = `${total ? (done / total) * 100 : 0}%`;
    if (track) track.setAttribute("aria-valuenow", String(done));
  };

  if (checklist.length) {
    const state = readState();
    checklist.forEach((box) => {
      box.checked = Boolean(state[box.dataset.check]);
      box.addEventListener("change", () => {
        updateChecklist();
        writeState();
      });
    });
    updateChecklist();
  }

  if (reset) {
    reset.addEventListener("click", () => {
      checklist.forEach((box) => {
        box.checked = false;
      });
      updateChecklist();
      writeState();
    });
  }
})();
