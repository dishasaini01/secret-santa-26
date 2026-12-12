import React from "react";
import Link from "next/link";

const STEPS = [
  {
    number: "01",
    title: "Write a letter",
    body: "Share 100–1,000 characters of warmth, perspective, or encouragement for a complete stranger. No account, no profile.",
  },
  {
    number: "02",
    title: "Wait for Christmas",
    body: "Once submissions close on December 24, every letter is randomly paired so no one ever receives their own words.",
  },
  {
    number: "03",
    title: "Open on December 25",
    body: "A stranger's letter arrives in your inbox — no sender name, no recipient info, just something human to read.",
  },
];

export function HowItWorks() {
  return (
    <section className="mx-auto mt-14 max-w-2xl px-4 pb-16 text-center">
      <p className="text-xs font-semibold uppercase tracking-[0.18em] text-[#B7CCBF]">
        Secret Santa, but with words
      </p>
      <h2 className="mt-2 text-xl sm:text-2xl font-bold tracking-tight text-[#F7F3EA]">
        A small experiment in human kindness.
      </h2>
      <p className="mx-auto mt-2.5 max-w-lg text-sm leading-relaxed text-[#C7D8CD]">
        You don&apos;t need to buy anything, reveal anything, or know anyone.
        Write what you wish someone might need to hear — sometimes we need those
        words just as much ourselves.
      </p>

      <div className="mt-8 grid gap-4 sm:grid-cols-3 text-left">
        {STEPS.map((step) => (
          <div
            key={step.number}
            className="rounded-2xl border border-white/12 bg-white/[0.06] p-5 backdrop-blur-xs"
          >
            <span className="text-xs font-bold tracking-widest text-[#E58A8A]">
              STEP {step.number}
            </span>
            <h3 className="mt-1.5 text-base font-semibold text-[#F7F3EA]">
              {step.title}
            </h3>
            <p className="mt-1.5 text-xs leading-relaxed text-[#C7D8CD]">
              {step.body}
            </p>
          </div>
        ))}
      </div>

      <footer className="mt-12 border-t border-white/10 pt-6 text-xs leading-relaxed text-[#9DB6A8]">
        <p>
          This is a community kindness project, not a personal advice or crisis
          service.
        </p>
        <p className="mt-1.5">
          All email addresses and letters are permanently deleted after January
          15.{" "}
          <Link
            href="/privacy"
            className="text-[#E6EFE9] underline decoration-white/30 underline-offset-4 hover:text-white"
          >
            Read our privacy &amp; safety promise
          </Link>
        </p>
      </footer>
    </section>
  );
}
