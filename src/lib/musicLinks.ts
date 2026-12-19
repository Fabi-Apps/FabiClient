export interface MusicPlatform {
  id: 'youtube-music' | 'youtube' | 'spotify' | 'soundcloud' | 'apple-music'
  name: string
  url: string
}

/** External music services; playback and account access stay with each platform. */
export const MUSIC_PLATFORMS: MusicPlatform[] = [
  { id: 'youtube-music', name: 'YouTube Music', url: 'https://music.youtube.com/' },
  { id: 'youtube', name: 'YouTube', url: 'https://www.youtube.com/music' },
  { id: 'spotify', name: 'Spotify', url: 'https://open.spotify.com/' },
  { id: 'soundcloud', name: 'SoundCloud', url: 'https://soundcloud.com/' },
  { id: 'apple-music', name: 'Apple Music', url: 'https://music.apple.com/' },
]
