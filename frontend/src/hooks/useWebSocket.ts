import { useEffect, useRef, useState, useCallback } from 'react'
import { useAuthStore } from '../store/authStore'

export interface ExecutionProgress {
  type: string
  assignmentId: string
  testNumber: number
  totalTests: number
  testName: string
  passed: boolean
  output: string
  errorOutput: string
  executionTimeMs: number
  feedback: string
}

export function useExecutionWebSocket() {
  const [progress, setProgress] = useState<ExecutionProgress | null>(null)
  const [connected, setConnected] = useState(false)
  const wsRef = useRef<WebSocket | null>(null)
  const user = useAuthStore((state) => state.user)

  const connect = useCallback(() => {
    if (!user?.userId) return

    const ws = new WebSocket('ws://localhost:8080/ws')
    wsRef.current = ws

    ws.onopen = () => {
      setConnected(true)
      // STOMP CONNECT frame
      ws.send(
        'CONNECT\n' +
        'accept-version:1.2\n' +
        'host:localhost\n' +
        '\n' +
        '\x00'
      )

      // Subscribe to user-specific execution topic
      ws.send(
        'SUBSCRIBE\n' +
        'id:sub-0\n' +
        'destination:/topic/execution/' + user.userId + '\n' +
        '\n' +
        '\x00'
      )
    }

    ws.onmessage = (event) => {
      const message = event.data as string
      if (message.startsWith('MESSAGE')) {
        const bodyStart = message.indexOf('\n\n') + 2
        const body = message.substring(bodyStart, message.length - 1)
        try {
          const data = JSON.parse(body) as ExecutionProgress
          setProgress(data)
        } catch {
          // ignore non-JSON messages
        }
      }
    }

    ws.onclose = () => {
      setConnected(false)
    }

    ws.onerror = () => {
      setConnected(false)
    }
  }, [user?.userId])

  const disconnect = useCallback(() => {
    if (wsRef.current) {
      wsRef.current.close()
      wsRef.current = null
    }
    setConnected(false)
  }, [])

  useEffect(() => {
    return () => {
      disconnect()
    }
  }, [disconnect])

  return { connect, disconnect, connected, progress, setProgress }
}
