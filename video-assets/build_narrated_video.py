from __future__ import annotations

import csv
import math
import shutil
import subprocess
import wave
from dataclasses import dataclass
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "video-assets" / "own-recording-edit"
SLIDES = ASSETS / "chapter-slides"
NARRATION = ASSETS / "narration"
SOURCE_VIDEO = Path(r"D:\gun demo\Desktop\Desktop 2026.12.02 - 21.13.26.06.mp4")
OUTPUT = ASSETS / "final"
SEGMENTS = OUTPUT / "segments"
FINAL_VIDEO = OUTPUT / "HotelBookingSystem_Narrated.mp4"
IMAGE_VOICE = OUTPUT / "image-voiceover.wav"
CAPTIONS = OUTPUT / "English-captions.srt"

FFMPEG_CANDIDATES = [
    Path(r"D:\剪映\JianyingPro\11.6.0.14552\ffmpeg.exe"),
    Path(shutil.which("ffmpeg") or ""),
]


@dataclass
class Segment:
    kind: str
    label: str
    duration: float
    image: Path | None = None
    narration: Path | None = None
    start: float | None = None
    end: float | None = None


def find_ffmpeg() -> Path:
    for candidate in FFMPEG_CANDIDATES:
        if candidate.is_file():
            return candidate
    raise FileNotFoundError("FFmpeg was not found.")


def wave_duration(path: Path) -> float:
    with wave.open(str(path), "rb") as audio:
        return audio.getnframes() / audio.getframerate()


def run(command: list[str]) -> None:
    completed = subprocess.run(
        command,
        stdout=subprocess.DEVNULL,
        stderr=subprocess.PIPE,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    if completed.returncode != 0:
        raise RuntimeError("FFmpeg failed:\n" + completed.stderr[-4000:])


def card(number: str, extra_padding: float = 0.65) -> Segment:
    narration = NARRATION / f"{number}.wav"
    image = next(SLIDES.glob(f"{number}-*.png"))
    return Segment(
        kind="card",
        label=image.stem,
        duration=wave_duration(narration) + extra_padding,
        image=image,
        narration=narration,
    )


def clip(label: str, start: float, end: float) -> Segment:
    return Segment(kind="clip", label=label, duration=end - start, start=start, end=end)


def timeline() -> list[Segment]:
    return [
        card("01"),
        card("02"),
        card("03"),
        card("04"),
        clip("Recorded login and dashboard", 39.5, 55.5),
        card("05"),
        clip("Recorded guest and booking workflow", 56.0, 117.5),
        card("06"),
        clip("Recorded reservation workflow", 120.0, 149.0),
        card("07"),
        clip("Recorded bookings and reports", 160.0, 182.0),
        card("08"),
        clip("Recorded JUnit test run", 184.0, 197.0),
        card("09"),
        clip("Recorded application after test run", 207.0, 220.0),
        card("10"),
        card("11"),
    ]


def encode_card(ffmpeg: Path, segment: Segment, target: Path, index: int) -> None:
    run([
        str(ffmpeg), "-y", "-hide_banner", "-loglevel", "error",
        "-loop", "1", "-framerate", "30", "-i", str(segment.image),
        "-i", str(segment.narration),
        "-t", f"{segment.duration:.3f}",
        "-vf", "scale=1920:1080:flags=lanczos,setsar=1,format=yuv420p",
        "-af", "aresample=48000,apad=pad_dur=1.0",
        "-r", "30",
        "-c:v", "h264_mf", "-b:v", "6M",
        "-c:a", "aac", "-b:a", "192k", "-ar", "48000", "-ac", "2",
        "-movflags", "+faststart",
        str(target),
    ])


def encode_clip(ffmpeg: Path, segment: Segment, target: Path) -> None:
    duration = segment.end - segment.start
    run([
        str(ffmpeg), "-y", "-hide_banner", "-loglevel", "error",
        "-i", str(SOURCE_VIDEO),
        "-ss", f"{segment.start:.3f}", "-t", f"{duration:.3f}",
        "-vf",
        "fps=30,crop=1300:788:310:132,scale=1600:-2,"
        "pad=1920:1080:(ow-iw)/2:(oh-ih)/2:color=0x091426,setsar=1,format=yuv420p",
        "-af", "aresample=48000",
        "-r", "30",
        "-c:v", "h264_mf", "-b:v", "6M",
        "-c:a", "aac", "-b:a", "192k", "-ar", "48000", "-ac", "2",
        "-movflags", "+faststart",
        str(target),
    ])


def write_srt(segments: list[Segment]) -> None:
    current = 0.0
    lines: list[str] = []
    caption_index = 1
    narration_text = {
        row["Image"]: row["Narration"]
        for row in csv.DictReader((NARRATION / "narration.csv").open(encoding="utf-8-sig"))
    }
    for segment in segments:
        if segment.kind == "card":
            number = segment.image.name[:2]
            start = format_timestamp(current)
            end = format_timestamp(current + segment.duration - 0.15)
            lines.extend([
                str(caption_index),
                f"{start} --> {end}",
                narration_text[number],
                "",
            ])
            caption_index += 1
        current += segment.duration
    CAPTIONS.write_text("\n".join(lines), encoding="utf-8")


def format_timestamp(seconds: float) -> str:
    milliseconds = int(round(seconds * 1000))
    hours, remainder = divmod(milliseconds, 3_600_000)
    minutes, remainder = divmod(remainder, 60_000)
    secs, millis = divmod(remainder, 1000)
    return f"{hours:02d}:{minutes:02d}:{secs:02d},{millis:03d}"


def build_image_voiceover(segments: list[Segment]) -> None:
    with wave.open(str(IMAGE_VOICE), "wb") as sink:
        sink.setnchannels(1)
        sink.setsampwidth(2)
        sink.setframerate(48000)
        for segment in segments:
            target_samples = int(round(segment.duration * 48000))
            if segment.kind == "card":
                with wave.open(str(segment.narration), "rb") as source:
                    if source.getnchannels() != 1 or source.getsampwidth() != 2 or source.getframerate() != 48000:
                        raise RuntimeError("Narration WAV format is not 48 kHz mono 16-bit.")
                    samples = source.readframes(source.getnframes())
                    sink.writeframesraw(samples)
                    written = source.getnframes()
                if written < target_samples:
                    sink.writeframesraw(b"\x00\x00" * (target_samples - written))
            else:
                sink.writeframesraw(b"\x00\x00" * target_samples)


def main() -> None:
    if not SOURCE_VIDEO.is_file():
        raise FileNotFoundError(SOURCE_VIDEO)
    SEGMENTS.mkdir(parents=True, exist_ok=True)
    for old in SEGMENTS.glob("*.mp4"):
        old.unlink()
    ffmpeg = find_ffmpeg()
    segments = timeline()
    concat_lines: list[str] = []
    manifest_rows: list[dict[str, str]] = []
    cursor = 0.0

    for index, segment in enumerate(segments, start=1):
        target = SEGMENTS / f"{index:02d}.mp4"
        if segment.kind == "card":
            encode_card(ffmpeg, segment, target, index)
        else:
            encode_clip(ffmpeg, segment, target)
        concat_lines.append(f"file '{target.as_posix()}'")
        manifest_rows.append({
            "start_seconds": f"{cursor:.3f}",
            "end_seconds": f"{cursor + segment.duration:.3f}",
            "kind": segment.kind,
            "source": segment.label,
            "duration_seconds": f"{segment.duration:.3f}",
        })
        cursor += segment.duration

    concat_file = SEGMENTS / "concat.txt"
    concat_file.write_text("\n".join(concat_lines) + "\n", encoding="utf-8")
    run([
        str(ffmpeg), "-y", "-hide_banner", "-loglevel", "error",
        "-f", "concat", "-safe", "0", "-i", str(concat_file),
        "-c", "copy", "-movflags", "+faststart", str(FINAL_VIDEO),
    ])

    with (OUTPUT / "edit-manifest.csv").open("w", newline="", encoding="utf-8") as stream:
        writer = csv.DictWriter(
            stream,
            fieldnames=["start_seconds", "end_seconds", "kind", "source", "duration_seconds"],
        )
        writer.writeheader()
        writer.writerows(manifest_rows)

    write_srt(segments)
    build_image_voiceover(segments)
    print(FINAL_VIDEO)


if __name__ == "__main__":
    main()
