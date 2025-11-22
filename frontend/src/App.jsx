import React, {useEffect, useState} from 'react';
import axios from 'axios';

export default function App(){
  const [channels,setChannels]=useState([]);
  const [url,setUrl]=useState(null);
  const [phone,setPhone]=useState('');
  const [password,setPassword]=useState('');
  const [token,setToken]=useState('');

  useEffect(()=>{
    axios.get('/api/v1/channels').then(r=>setChannels(r.data)).catch(()=>{
      setChannels([{id:1,name:'Demo Channel',streamUrl:'http://localhost:8082/audio/demo.mp3',isDemo:true}]);
    })
  },[]);

  const login = async ()=>{
    try{
      const r = await axios.post('/api/v1/auth/login', {phone, password});
      setToken(r.data.accessToken);
      alert('Logged in');
    }catch(e){ alert('Login failed') }
  }

  return (
    <div style={{padding:20,fontFamily:'Arial'}}>
      <h2>Streaming MVP — Demo</h2>
      <div style={{display:'flex',gap:20}}>
        <div style={{flex:1}}>
          <h3>Channels</h3>
          {channels.map(c=> (
            <div key={c.id} style={{marginBottom:10}}>
              <strong>{c.name}</strong><br/>
              <button onClick={()=>setUrl(c.streamUrl)}>Play</button>
            </div>
          ))}
        </div>
        <div style={{width:300}}>
          <h3>Auth</h3>
          <input placeholder='phone' value={phone} onChange={e=>setPhone(e.target.value)} style={{width:'100%'}}/><br/>
          <input placeholder='password' type='password' value={password} onChange={e=>setPassword(e.target.value)} style={{width:'100%',marginTop:8}}/><br/>
          <button onClick={login} style={{marginTop:8}}>Login</button>
          <div style={{marginTop:12}}><small>Token: {token? token.substring(0,20)+'...': '—'}</small></div>
        </div>
      </div>

      {url && (
        <div style={{marginTop:20}}>
          <audio src={url} controls autoPlay style={{width:'100%'}} />
        </div>
      )}
    </div>
  )
}
