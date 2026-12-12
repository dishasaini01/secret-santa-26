"use client";

import React, { useEffect, useState } from "react";
import { ProjectStatsResponse } from "@/lib/api";

interface Props {
  stats: ProjectStatsResponse | null;
}

function getTimeLeft(targetIso: string) {
  const target = new Date(targetIso).getTime();
  const now = Date.now();
  const diff = Math.max(0, target - now);
  const days = Math.floor(diff / (1000 * 60 * 60 * 24));
  const hours = Math.floor((diff / (1000 * 60 * 60)) % 24);
  return { days, hours, arrived: diff === 0 };
}

export function ChristmasCountdown({ stats }: Props) {
  const deliveryTarget = stats?.deliveryDate ?? "2026-12-25T08:00:00Z";
  const [countdown, setCountdown] = useState(() => getTimeLeft(deliveryTarget));

  useEffect(() => {
    setCountdown(getTimeLeft(deliveryTarget));
    const timer = setInterval(() => {
      setCountdown(getTimeLeft(deliveryTarget));
    }, 60_000);
    return () => clearInterval(timer);
  }, [deliveryTarget]);

  return (
    <div className="flex flex-wrap items-center justify-center gap-2.5 text-xs text-[#D5E3DA]">
      <span className="inline-flex items-center gap-1.5 rounded-full border border-white/15 bg-white/8 px-3 py-1 backdrop-blur-xs">
        <span className="h-1.5 w-1.5 rounded-full bg-[#E56B6B]" />
        {countdown.arrived ? (
          <span>Christmas Day is here</span>
        ) : (
          <span>
            {countdown.days} {countdown.days === 1 ? "day" : "days"},{" "}
            {countdown.hours}h until December 25
          </span>
        )}
      </span>

      {stats !== null && (
        <span className="inline-flex items-center gap-1.5 rounded-full border border-white/15 bg-white/8 px-3 py-1 backdrop-blur-xs">
          <span aria-hidden="true">✳</span>
          <span>
            {stats.totalLetters === 1
              ? "1 stranger has written a letter"
              : `${stats.totalLetters.toLocaleString()} strangers participating`}
          </span>
        </span>
      )}

      {stats !== null && stats.totalReactions > 0 && (
        <span className="inline-flex items-center gap-1.5 rounded-full border border-white/15 bg-white/8 px-3 py-1 backdrop-blur-xs">
          <span aria-hidden="true">♥</span>
          <span>
            {stats.totalReactions.toLocaleString()} letters made someone&apos;s
            Christmas brighter
          </span>
        </span>
      )}
    </div>
  );
}
