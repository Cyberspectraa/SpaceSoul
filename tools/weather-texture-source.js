// Original 128x32 weather alpha atlas. Four 32x32 tiles: dust, plume, streak, crystal.
function clamp(x){return Math.max(0,Math.min(1,x));}
function smooth(a,b,x){let t=clamp((x-a)/(b-a));return t*t*(3-2*t);}
function hash(x,y){let n=Math.imul(x+127,374761393)^Math.imul(y+57,668265263);n=Math.imul(n^(n>>>13),1274126177);return ((n^(n>>>16))>>>0)/4294967295;}
function noise(x,y){let i=Math.floor(x),j=Math.floor(y),a=smooth(0,1,x-i),b=smooth(0,1,y-j);return (hash(i,j)*(1-a)+hash(i+1,j)*a)*(1-b)+(hash(i,j+1)*(1-a)+hash(i+1,j+1)*a)*b;}
function pixels(){
 let raw=[];
 for(let y=0;y<32;y++){
  raw.push(0);
  for(let k=0;k<128;k++){
   let tile=Math.floor(k/32),x=k%32,u=(x-15.5)/15.5,v=(y-15.5)/15.5;
   let n=noise(x/5+tile*11,y/4),fine=noise(x/2+tile*17,y/2),r=Math.hypot(u,v),a=0;
   if(tile===0){let edge=Math.hypot(u*.92,(v+.10*Math.sin(u*6))*1.1);a=(1-smooth(.24,.96,edge+(n-.5)*.26))*(.38+.5*n+.12*fine);}
   if(tile===1){a=(1-smooth(.22,.97,r+(n-.5)*.32))*(.46+.45*n+.09*fine);}
   if(tile===2){let head=smooth(-.98,-.05,u)*(1-smooth(.69,.98,u));a=head*(1-smooth(.08,.89,Math.abs(v)))*(.3+.7*smooth(-.9,.75,u));}
   if(tile===3){let cross=Math.max((1-smooth(.07,.25,Math.abs(u)))*(1-smooth(.28,.92,Math.abs(v))),(1-smooth(.07,.25,Math.abs(v)))*(1-smooth(.28,.92,Math.abs(u))));a=Math.max(cross*.85,(1-smooth(.08,.58,r))*.7);}
   if(x<1||x>30||y<1||y>30)a=0;
   raw.push(255,255,255,Math.round(255*clamp(a)));
  }
 }
 return raw;
}
