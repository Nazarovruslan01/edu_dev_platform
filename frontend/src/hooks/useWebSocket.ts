import { useCallback, useRef, useState } from 'react'
import { Client, type IMessage } from '@stomp/stompjs'
import { useAuthStore } from '../store/authStore'
import type { ExecutionProgress } from '../types'

export function useExecutionWebSocket() {
  const [progress, setProgress] = useState<ExecutionProgress | null>(null)
  const [connected, setConnected] = useState(false)
  const clientRef = useRef<Client | null>(null)
  const user = useAuthStore((state) => state.user)

  const connect = useCallback(() => {
    if (!user?.userId) return
    if (clientRef.current?.active) return

    const wsUrl = (import.meta.env.VITE_WS_URL as string) ?? 'ws://localhost:8080/api/ws'

    const client = new Client({
      brokerURL: wsUrl,
      reconnectDelay: 0,
      onConnect: () => {
        setConnected(true)
        client.subscribe(`/topic/execution/${user.userId}`, (message: IMessage) => {
          try {
            const data = JSON.parse(message.body) as ExecutionProgress
            setProgress(data)
          } catch {
            // ignore malformed messages
          }
        })
      },
      onDisconnect: () => setConnected(false),
      onStompError: () => setConnected(false),
    })

    clientRef.current = client
    client.activate()
  }, [user?.userId])

  const disconnect = useCallback(() => {
    if (clientRef.current) {
      clientRef.current.deactivate()
      clientRef.current = null
    }
    setConnected(false)
  }, [])

  return { connect, disconnect, connected, progress, setProgress }
}
