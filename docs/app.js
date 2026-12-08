const $=id=>document.getElementById(id)
const profiles={Standard:[46,18,5,1],Compact:[36,15,3,1],"Big hands":[62,24,8,1],"Low vision":[66,31,6,5]}
const themes={Light:["#e9e7e2","#fff","#161616"],Dark:["#171717","#2c2c2c","#f5f5f5"],Sand:["#e8dfcf","#fbf7ee","#2e261b"],Blue:["#dce4ec","#fff","#10263d"],Green:["#dee6de","#fff","#162b1c"],Contrast:["#000","#000","#ff0"]}
const langs={English:["qwertyuiop","asdfghjkl","zxcvbnm"],Français:["azertyuiop","qsdfghjklm","wxcvbn"],Español:["qwertyuiop","asdfghjklñ","zxcvbnm"],العربية:["ابتثجحخ","دذرزسشص","ضطظعغفق","كلمنهوي"]}
const root=document.documentElement.style
const press=(group,name)=>[...$(group).children].forEach(b=>b.setAttribute("aria-pressed",b.textContent===name))
const button=(label,action,cls="")=>{const b=document.createElement("button");b.type="button";b.textContent=label;b.className=cls;b.onclick=action;return b}
function theme(name){const [bg,key,text]=themes[name];root.setProperty("--bg",bg);root.setProperty("--key",key);root.setProperty("--text",text);$("device").classList.toggle("contrast",name==="Contrast");press("themes",name)}
function profile(name){const [h,f,g,t]=profiles[name];root.setProperty("--h",h+"px");root.setProperty("--f",f+"px");root.setProperty("--g",g+"px");theme(Object.keys(themes)[t]);press("profiles",name)}
function lang(name){const out=$("out"),keys=$("keys");keys.textContent="";keys.dir=name==="العربية"?"rtl":"ltr";out.textContent=""
const row=items=>{const r=document.createElement("div");r.className="row";r.append(...items);keys.append(r)}
langs[name].forEach(line=>row([...line].map(c=>button(c,()=>out.textContent+=c))))
row([button("⌫",()=>out.textContent=out.textContent.slice(0,-1)),button("␣",()=>out.textContent+=" ","wide"),button("✕",()=>out.textContent="")])
press("langs",name)}
;[["profiles",profiles,profile],["themes",themes,theme],["langs",langs,lang]].forEach(([id,set,fn])=>Object.keys(set).forEach(n=>$(id).append(button(n,()=>fn(n)))))
lang("English")
profile("Standard")
