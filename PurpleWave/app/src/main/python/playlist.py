"""Небольшой Python-модуль Purple Wave: хранит недавно выбранные треки."""

_recent_tracks = []

def remember_track(name: str) -> None:
    if name:
        if name in _recent_tracks:
            _recent_tracks.remove(name)
        _recent_tracks.insert(0, name)
        del _recent_tracks[30:]

def recent_tracks():
    return list(_recent_tracks)
