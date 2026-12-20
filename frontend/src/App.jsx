import { useEffect, useState } from 'react'
import axios from 'axios'

export default function App() {
  const [status, setStatus] = useState('checking...')

  useEffect(() => {
    axios.get('/api/health')
      .then(res => setStatus(JSON.stringify(res.data)))
      .catch(err => setStatus('Backend not reachable: ' + err.message))
  }, [])

  return (
    <div style={{ padding: 40 }}>
      <h1>🍕 Food Fiesta</h1>
      <p>Backend status: {status}</p>
    </div>
  )
}