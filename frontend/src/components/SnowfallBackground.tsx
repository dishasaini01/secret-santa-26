import React from "react";

const FLAKES = [
  { left: "6%", size: 4, duration: "10s", delay: "0s" },
  { left: "14%", size: 3, duration: "13s", delay: "1.8s" },
  { left: "24%", size: 5, duration: "11s", delay: "3.5s" },
  { left: "37%", size: 3, duration: "14s", delay: "0.6s" },
  { left: "48%", size: 4, duration: "12s", delay: "4.5s" },
  { left: "61%", size: 3, duration: "13.5s", delay: "2.2s" },
  { left: "73%", size: 5, duration: "10.5s", delay: "1.1s" },
  { left: "84%", size: 4, duration: "12.5s", delay: "4s" },
  { left: "93%", size: 3, duration: "15s", delay: "2.8s" },
];

export function SnowfallBackground() {
  return (
    <div
      className="pointer-events-none fixed inset-0 overflow-hidden z-0"
      aria-hidden="true"
    >
      {FLAKES.map((flake, idx) => (
        <span
          key={idx}
          className="snowflake-dot absolute -top-4 rounded-full bg-white/40 blur-[0.5px]"
          style={{
            left: flake.left,
            width: `${flake.size}px`,
            height: `${flake.size}px`,
            animationDuration: flake.duration,
            animationDelay: flake.delay,
          }}
        />
      ))}
    </div>
  );
}
